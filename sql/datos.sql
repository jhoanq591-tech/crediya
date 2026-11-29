-- Datos ficticios para probar. Las claves de ejemplo están en el README; aquí solo va su hash.

INSERT INTO empleados (nombre, documento, rol, correo, salario, clave_hash) VALUES
  ('Laura Gomez', '1001', 'Administrador', 'laura@ejemplo.com', 3500000, 'pbkdf2$210000$92Utq4i2xpUx7iU5zWpI8w==$SHQOqpqWiVEhHat1RTbAlExTvKLuQTiNG0vKPAkW0ak='),
  ('Mario Rojas', '1002', 'Asesor', 'mario@ejemplo.com', 2200000, 'pbkdf2$210000$FtQ2AMQA5LCNWED4/IW8LQ==$RRoA/Kx8KlzxaXKgnY+W3JJFoE4B3X9T0iNgfIKlwjg='),
  ('Sofia Perez', '1003', 'Cobrador', 'sofia@ejemplo.com', 1800000, 'pbkdf2$210000$H25LSCOWFBkBsn8QALyQzw==$QF+s7FYNILRsc4ZBS7X6dAaP9Ig3gfLBU/4ss3qclZs=');

INSERT INTO clientes (nombre, documento, correo, telefono, ingresos, clave_hash) VALUES
  ('Carlos Ruiz', '2001', 'carlos@ejemplo.com', '3000000001', 2000000, 'pbkdf2$210000$KAnqxuDI4DQY9yv48SiW/Q==$Rj3AJfLqek9Hd6R1l4btaFpgXfvv6cENwGll0bqvOAs='),
  ('Ana Torres', '2002', 'ana@ejemplo.com', '3000000002', 3000000, 'pbkdf2$210000$Kd/054oth7a/fgjCSIX9cQ==$U1czODBnUutME4rJPcZmMzjuvzqv7eFYL3jVOPy1+Gk='),
  ('Pedro Castro', '2003', 'pedro@ejemplo.com', '3000000003', 1500000, 'pbkdf2$210000$dBnDJNJXKrM2brugcL2SEA==$PTiFJU/ZanUyGgTe0891Ob3R7w9EkoMgQolfXO6aFC4=');

-- 1: aprobado al día   2: aprobado y moroso   3: pagado   4: pendiente   5: cancelado
INSERT INTO prestamos (cliente_id, empleado_id, monto, interes, cuotas, fecha_inicio, estado) VALUES
  (1, 1, 1000000, 5, 10, CURDATE(), 'aprobado'),
  (2, 1, 2000000, 4, 12, DATE_SUB(CURDATE(), INTERVAL 75 DAY), 'aprobado'),
  (3, 1,  500000, 3,  5, DATE_SUB(CURDATE(), INTERVAL 90 DAY), 'pagado'),
  (1, NULL, 300000, 5, 3, CURDATE(), 'pendiente'),
  (2, 1,  800000, 4,  4, DATE_SUB(CURDATE(), INTERVAL 20 DAY), 'cancelado');

INSERT INTO pagos (prestamo_id, fecha_pago, monto) VALUES
  (2, DATE_SUB(CURDATE(), INTERVAL 45 DAY), 200000),
  (3, DATE_SUB(CURDATE(), INTERVAL 60 DAY), 250000),
  (3, DATE_SUB(CURDATE(), INTERVAL 30 DAY), 265000);
