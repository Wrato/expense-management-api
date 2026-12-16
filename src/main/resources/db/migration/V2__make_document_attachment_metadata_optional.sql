-- Los documentos se respaldan con una URL pública externa; no se carga un binario al sistema.
ALTER TABLE document_attachments
    ALTER COLUMN original_filename DROP NOT NULL,
    ALTER COLUMN mime_type DROP NOT NULL,
    ALTER COLUMN byte_size DROP NOT NULL;
