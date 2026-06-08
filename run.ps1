# Create bin folder if it doesn't exist
if (!(Test-Path -Path bin)) {
    New-Item -ItemType Directory -Path bin | Out-Null
}

Write-Host "Compiling Java files..." -ForegroundColor Cyan
javac -d bin src/com/todoapp/TodoItem.java src/com/todoapp/TodoManager.java src/com/todoapp/CustomComponents.java src/com/todoapp/TodoApp.java

if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilation successful! Running application..." -ForegroundColor Green
    java -cp bin com.todoapp.TodoApp
} else {
    Write-Host "Compilation failed." -ForegroundColor Red
}
