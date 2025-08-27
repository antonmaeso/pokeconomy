# Pokeconomy

A Pokemon market economy simulation application.

## Running the Application

### Unix/Linux/macOS

To run the application on Unix/Linux/macOS systems, use the provided shell script:

```bash
./run.sh
```

If you encounter permission issues, you may need to make the script executable:

```bash
chmod +x run.sh
```

### Windows

To run the application on Windows systems, use the provided batch script:

```
run.bat
```

### Manual Execution

If you prefer to run the application manually, you can use the following Maven command from the project root directory:

```bash
mvn spring-boot:run -pl ShellUI
```

## Application Features

This application provides a shell interface to interact with a Pokemon marketplace. You can:

- Add, list, find, update, and delete Pokemon
- Manage user portfolios
- Execute market transactions

For more information on available commands, use the `help` command once the application is running.