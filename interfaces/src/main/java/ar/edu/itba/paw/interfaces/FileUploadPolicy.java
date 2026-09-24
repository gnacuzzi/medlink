package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.model.exceptions.InvalidParameterException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public final class FileUploadPolicy {

    public static final int MAX_UPLOAD_SIZE_BYTES = 5 * 1024 * 1024;
    private static final int MAX_DOCX_ENTRIES = 256;
    private static final int MAX_DOCX_UNCOMPRESSED_BYTES = 20 * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "jpg", "jpeg", "png", "doc", "docx");
    private static final byte[] OLE_SIGNATURE = new byte[]{
            (byte) 0xd0, (byte) 0xcf, 0x11, (byte) 0xe0, (byte) 0xa1, (byte) 0xb1, 0x1a, (byte) 0xe1
    };
    private static final byte[] WORD_DOCUMENT_STREAM = new byte[]{
            'W', 0, 'o', 0, 'r', 0, 'd', 0, 'D', 0, 'o', 0, 'c', 0, 'u', 0, 'm', 0, 'e', 0, 'n', 0, 't', 0
    };

    private FileUploadPolicy() {
    }

    public static String validateAndSanitize(final String filename, final byte[] content) {
        final String sanitized = sanitizeFilename(filename);
        if (content == null || content.length == 0) {
            throw new InvalidParameterException("File is required");
        }
        if (content.length > MAX_UPLOAD_SIZE_BYTES) {
            throw new InvalidParameterException("File exceeds the 5 MB size limit");
        }

        final String extension = extensionOf(sanitized);
        if (!ALLOWED_EXTENSIONS.contains(extension) || !contentMatchesExtension(extension, content)) {
            throw new InvalidParameterException("Unsupported file type or content");
        }
        return sanitized;
    }

    public static String contentType(final String filename, final byte[] content) {
        final String extension = extensionOf(filename);
        if (!ALLOWED_EXTENSIONS.contains(extension) || !contentMatchesExtension(extension, content)) {
            return "application/octet-stream";
        }
        switch (extension) {
            case "pdf":
                return "application/pdf";
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "png":
                return "image/png";
            case "doc":
                return "application/msword";
            case "docx":
                return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
            default:
                return "application/octet-stream";
        }
    }

    public static String sanitizeFilename(final String filename) {
        if (filename == null) {
            throw new InvalidParameterException("Filename is required");
        }
        String sanitized = filename.replace('\\', '/');
        sanitized = sanitized.substring(sanitized.lastIndexOf('/') + 1)
                .replaceAll("[\\p{C}]", "")
                .replaceAll("[^\\p{L}\\p{N}._() -]", "_")
                .replaceFirst("^\\.+", "_")
                .trim();
        if (sanitized.isEmpty() || ".".equals(sanitized) || "..".equals(sanitized)) {
            throw new InvalidParameterException("Filename is required");
        }
        if (sanitized.length() > 255) {
            throw new InvalidParameterException("Filename is too long");
        }
        return sanitized;
    }

    private static String extensionOf(final String filename) {
        if (filename == null) {
            return "";
        }
        final int dot = filename.lastIndexOf('.');
        return dot < 0 ? "" : filename.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private static boolean contentMatchesExtension(final String extension, final byte[] content) {
        switch (extension) {
            case "pdf":
                return startsWith(content, new byte[]{'%', 'P', 'D', 'F', '-'})
                        && containsNearEnd(content, new byte[]{'%', '%', 'E', 'O', 'F'}, 1024);
            case "jpg":
            case "jpeg":
                return startsWith(content, new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff})
                        && containsNearEnd(content, new byte[]{(byte) 0xff, (byte) 0xd9}, 32);
            case "png":
                return startsWith(content, new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0d, 0x0a, 0x1a, 0x0a})
                        && endsWith(content, new byte[]{0, 0, 0, 0, 'I', 'E', 'N', 'D', (byte) 0xae, 0x42, 0x60, (byte) 0x82});
            case "doc":
                return startsWith(content, OLE_SIGNATURE) && contains(content, WORD_DOCUMENT_STREAM);
            case "docx":
                return isWordOpenXml(content);
            default:
                return false;
        }
    }

    private static boolean isWordOpenXml(final byte[] content) {
        boolean contentTypes = false;
        boolean relationships = false;
        boolean document = false;
        int entries = 0;
        int expandedBytes = 0;
        final byte[] buffer = new byte[8192];

        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(content))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (++entries > MAX_DOCX_ENTRIES || entry.getName().contains("..") || entry.getName().startsWith("/")) {
                    return false;
                }
                contentTypes |= "[Content_Types].xml".equals(entry.getName());
                relationships |= "_rels/.rels".equals(entry.getName());
                document |= "word/document.xml".equals(entry.getName());
                int read;
                while ((read = zip.read(buffer)) != -1) {
                    expandedBytes += read;
                    if (expandedBytes > MAX_DOCX_UNCOMPRESSED_BYTES) {
                        return false;
                    }
                }
            }
            return contentTypes && relationships && document;
        } catch (IOException e) {
            return false;
        }
    }

    private static boolean startsWith(final byte[] content, final byte[] signature) {
        return content != null && content.length >= signature.length
                && Arrays.equals(Arrays.copyOf(content, signature.length), signature);
    }

    private static boolean endsWith(final byte[] content, final byte[] signature) {
        if (content == null || content.length < signature.length) {
            return false;
        }
        return Arrays.equals(Arrays.copyOfRange(content, content.length - signature.length, content.length), signature);
    }

    private static boolean containsNearEnd(final byte[] content, final byte[] signature, final int tailLength) {
        return contains(content, signature, Math.max(0, content.length - tailLength));
    }

    private static boolean contains(final byte[] content, final byte[] signature) {
        return contains(content, signature, 0);
    }

    private static boolean contains(final byte[] content, final byte[] signature, final int start) {
        if (content == null || signature.length == 0) {
            return false;
        }
        for (int i = start; i <= content.length - signature.length; i++) {
            boolean matches = true;
            for (int j = 0; j < signature.length; j++) {
                if (content[i + j] != signature[j]) {
                    matches = false;
                    break;
                }
            }
            if (matches) {
                return true;
            }
        }
        return false;
    }
}
