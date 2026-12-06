
# SecretAgent Messaging System

A Java-based client-server messaging application that demonstrates TCP socket programming, message decryption, file handling, and graphical user interface development.

## Project Overview

This project was originally developed as an academic Java programming project and later enhanced with a modern cybersecurity-inspired graphical interface.

The client sends encrypted messages to the server, where they are deciphered using a character-shift algorithm and returned to the client.


## Application Screenshots

### Main Interface

![Main Interface](screenshots/interface.png)

### Message Decryption

![Message Decryption](screenshots/decryption.png)


## Features

- Java TCP client-server communication
- Character-shift message decryption
- Modern dark-themed graphical interface
- Text file selection
- Side-by-side message panels
- Server connection status
- Save decrypted messages
- Clear message fields
- Background network processing
- Exception handling

## Technologies Used

- Java
- Java Swing
- TCP/IP Sockets
- Java File I/O
- Visual Studio Code

## Project Structure

    SecretAgent-Messaging-System/
    ├── src/
    │   ├── SecretAgentServer.java
    │   └── SecretAgentClientGUI.java
    ├── assets/
    │   └── server-header.jpg
    ├── screenshots/
    ├── .gitignore
    └── README.md

## How to Run

Requirements: Java JDK 21 or compatible version.

From the project root, compile the Java files:

    javac -d out src/SecretAgentServer.java src/SecretAgentClientGUI.java

Start the server:

    java -cp out SecretAgentServer

Open a second terminal and start the client:

    java -cp out SecretAgentClientGUI

The server runs on localhost using port 1236.

## Example

Encrypted message: >[bbe

Decrypted message: Hello

## Security Notice

The application is intended for local educational use.
It does not provide secure network transport or
production-grade encryption.


## Future Improvements

- Multiline message support
- Multiple simultaneous client connections
- Advanced encryption algorithms

## Author

Paul Aurele Rene

