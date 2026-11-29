-- CrediYa: tablas. Se ejecuta dentro de una base de datos vacía (ver README).
--   empleados 1 ---< prestamos >--- 1 clientes
--   prestamos 1 ---< pagos

CREATE TABLE empleados (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  documento VARCHAR(30) NOT NULL UNIQUE,
  rol VARCHAR(30) NOT NULL,
  correo VARCHAR(80),
  salario DECIMAL(12,2) NOT NULL CHECK (salario > 0),
  clave_hash VARCHAR(200) NOT NULL
);

CREATE TABLE clientes (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL,
  documento VARCHAR(30) NOT NULL UNIQUE,
  correo VARCHAR(80),
  telefono VARCHAR(20),
  ingresos DECIMAL(12,2) NOT NULL CHECK (ingresos > 0),
  clave_hash VARCHAR(200) NOT NULL
);

CREATE TABLE prestamos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  cliente_id INT NOT NULL,
  empleado_id INT,
  monto DECIMAL(12,2) NOT NULL CHECK (monto > 0),
  interes DECIMAL(5,2) NOT NULL,
  cuotas INT NOT NULL CHECK (cuotas > 0),
  fecha_inicio DATE NOT NULL,
  estado VARCHAR(20) NOT NULL CHECK (estado IN ('pendiente','aprobado','cancelado','pagado')),
  FOREIGN KEY (cliente_id) REFERENCES clientes(id),
  FOREIGN KEY (empleado_id) REFERENCES empleados(id)
);

CREATE TABLE pagos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  prestamo_id INT NOT NULL,
  fecha_pago DATE NOT NULL,
  monto DECIMAL(12,2) NOT NULL CHECK (monto > 0),
  FOREIGN KEY (prestamo_id) REFERENCES prestamos(id)
);
