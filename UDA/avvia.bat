@echo off
REM Compila i file Java
cd salabook
javac -cp "..\flatlaf-3.4.jar" -d .. *.java
cd ..

REM Avvio con FlatLaf nel classpath (tema scuro moderno)
java -cp "flatlaf-3.4.jar;." salabook.Main
pause
