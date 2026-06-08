@echo off
if not exist bin mkdir bin

echo Compiling Java files...
javac -d bin src\com\todoapp\TodoItem.java src\com\todoapp\TodoManager.java src\com\todoapp\CustomComponents.java src\com\todoapp\TodoApp.java

if %ERRORLEVEL% EQU 0 (
    echo Compilation successful! Running application...
    java -cp bin com.todoapp.TodoApp
) else (
    echo Compilation failed.
    pause
)
