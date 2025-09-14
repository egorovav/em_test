@echo off
echo Инициализация базы данных PostgreSQL...

psql -U postgres -h localhost -f init-db.sql

echo База данных bankdb создана успешно!
pause