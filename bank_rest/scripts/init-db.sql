-- Создание базы данных и пользователя для банковского приложения

-- Создание пользователя (если не существует)
DO
$do$
BEGIN
   IF NOT EXISTS (
      SELECT FROM pg_catalog.pg_roles
      WHERE  rolname = 'bankuser') THEN

      CREATE ROLE bankuser LOGIN PASSWORD 'bankpass';
   END IF;
END
$do$;

-- Создание базы данных
DROP DATABASE IF EXISTS bankdb;
CREATE DATABASE bankdb
    WITH 
    OWNER = bankuser
    ENCODING = 'UTF8'
    LC_COLLATE = 'en_US.utf8'
    LC_CTYPE = 'en_US.utf8'
    TABLESPACE = pg_default
    CONNECTION LIMIT = -1;

-- Предоставление прав пользователю
GRANT ALL PRIVILEGES ON DATABASE bankdb TO bankuser;

-- Подключение к созданной базе данных
\c bankdb

-- Предоставление прав на схему public
GRANT ALL ON SCHEMA public TO bankuser;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO bankuser;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO bankuser;