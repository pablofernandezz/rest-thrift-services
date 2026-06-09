# Distributed Services API (REST & Thrift) 🌐

> A client-server architecture built in Java demonstrating the implementation and comparison of RESTful APIs and RPC-based communication using Apache Thrift.

## 📖 About The Project

This repository explores distributed systems and service-oriented architectures. Developed as an academic project for the Computer Engineering degree, it provides a functional implementation of two different communication paradigms: a standard HTTP-based REST API and an efficient Remote Procedure Call (RPC) system using Apache Thrift.

The project highlights the differences in data serialization, communication efficiency, and architectural design when connecting decoupled client and server applications.

## ✨ Key Features

* **RESTful API Implementation:** Design and deployment of standard HTTP endpoints (GET, POST, PUT, DELETE) for stateless resource management and JSON data exchange.
* **Apache Thrift RPC:** Definition of `.thrift` IDL (Interface Definition Language) files to generate cross-language data structures and implement high-performance binary communication.
* **Client-Server Architecture:** Fully decoupled design allowing the client and server components to operate, scale, and be tested independently.
* **Build Automation:** Strict dependency management and project lifecycle execution using Apache Maven.

## 🛠️ Tech Stack

* **Language:** Java
* **Build Tool:** Apache Maven
* **Protocols & Frameworks:** REST, Apache Thrift, JSON

## 🚀 Getting Started

To get a local copy up and running and test the distributed services, follow these steps.

### Prerequisites

* Java Development Kit (JDK) 11 or higher
* [Apache Maven](https://maven.apache.org/install.html)
* [Apache Thrift Compiler](https://thrift.apache.org/docs/install/) (if you plan to recompile the `.thrift` files)

### Installation & Compilation

1. Clone the repository:
```bash
git clone https://github.com/pablofernandezz/rest-thrift-services.git
```
2. Navigate to the project directory:
```bash
cd rest-thrift-services
```
3. Use Maven to clean, compile, and install dependencies:
```bash
mvn clean install
```

## 💻 Usage
The project is divided into server and client modules. You will need to run the server first, and then execute client requests against it.

### Running the Server
Start the distributed server (REST/Thrift) by executing the main server class:
```bash
mvn exec:java -Dexec.mainClass="com.yourpackage.ServerMain"
```
### Running the Client
Open a new terminal window and execute the client application to interact with the server:
```bash
mvn exec:java -Dexec.mainClass="com.yourpackage.ClientMain"
(Note: Adjust the exec.mainClass paths to match your actual package structure).
```

## 👨‍💻 Author
Pablo Fernández Martí
LinkedIn: www.linkedin.com/in/pablo-fernandez-marti-526320415
GitHub: @pablofernandezz
