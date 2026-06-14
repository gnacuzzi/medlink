export interface StoredFileLinks {
  self: string;
  content: string;
}

export interface StoredFile {
  id: string;
  filename: string;
  contentType: string;
  sizeBytes: number;
  links: StoredFileLinks;
}
