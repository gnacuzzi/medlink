import { readdirSync, readFileSync, statSync } from "node:fs";
import path from "node:path";
import { describe, expect, it } from "vitest";

import { enMessages } from "@/src/i18n/messages/en";
import { esMessages } from "@/src/i18n/messages/es";
import type { Messages } from "@/src/i18n/types";

function flatten(messages: Messages, prefix = ""): Record<string, string> {
  return Object.entries(messages).reduce<Record<string, string>>((entries, [key, value]) => {
    const fullKey = prefix ? `${prefix}.${key}` : key;
    if (typeof value === "string") {
      entries[fullKey] = value;
    } else {
      Object.assign(entries, flatten(value, fullKey));
    }
    return entries;
  }, {});
}

function placeholders(message: string): string[] {
  return [...message.matchAll(/\{(\w+)\}/g)].map((match) => match[1]).sort();
}

function sourceFiles(directory: string): string[] {
  return readdirSync(directory).flatMap((entry) => {
    const fullPath = path.join(directory, entry);
    if (statSync(fullPath).isDirectory()) {
      return sourceFiles(fullPath);
    }
    return /\.tsx?$/.test(entry) && !/\.test\.tsx?$/.test(entry) ? [fullPath] : [];
  });
}

const es = flatten(esMessages);
const en = flatten(enMessages);
const root = path.resolve(__dirname, "../..");

describe("i18n catalogs", () => {
  it("define las mismas keys en español e inglés", () => {
    expect(Object.keys(en).sort()).toEqual(Object.keys(es).sort());
  });

  it("usan los mismos placeholders en ambos idiomas", () => {
    const mismatches = Object.keys(es)
      .filter((key) => key in en && placeholders(es[key]).join() !== placeholders(en[key]).join());
    expect(mismatches).toEqual([]);
  });

  it("no dejan textos vacíos", () => {
    const empty = [...Object.entries(es), ...Object.entries(en)].filter(([, value]) => value.trim() === "");
    expect(empty).toEqual([]);
  });

  it("ofrecen la forma singular de cada contador de resultados", () => {
    const withoutSingular = Object.keys(es)
      .filter((key) => key.endsWith(".results") && placeholders(es[key]).includes("count"))
      .filter((key) => !(key.replace(/\.results$/, ".resultSingular") in es));
    expect(withoutSingular).toEqual([]);
  });

  it("traducen todas las keys literales que usa la aplicación", () => {
    const usedKeys = new Set(
      [...sourceFiles(path.join(root, "src")), ...sourceFiles(path.join(root, "app"))].flatMap((file) =>
        [...readFileSync(file, "utf8").matchAll(/\bt\(\s*["']([\w-]+(?:\.[\w-]+)+)["']/g)].map((match) => match[1]),
      ),
    );
    const missing = [...usedKeys].filter((key) => !(key in es) || !(key in en)).sort();
    expect(missing).toEqual([]);
  });
});
