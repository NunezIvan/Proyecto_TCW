-- La identidad institucional se resuelve con credenciales locales.
-- Se conserva el catálogo histórico, pero se desactiva el tipo SSO.

UPDATE tipo_documento
SET activo = FALSE
WHERE codigo = 'SSO';
