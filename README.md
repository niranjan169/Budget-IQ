# Budget-IQ 📊

**Budget-IQ** (formerly Fiscal-Check) is a high-performance, production-grade Java CLI application designed to transform raw financial data into actionable insights. Built with a focus on accuracy and ease of use, it helps users adhere to the **50/30/20 budget rule** by automatically categorizing transactions, detecting spending anomalies, and generating comprehensive financial health reports.

---

## 🚀 Key Features

- **Intuitive Interactive CLI**: A seamless user experience with a clean, command-driven interface.
- **Smart Categorization**: Automatically groups transactions into *Needs*, *Wants*, and *Savings* based on configurable rules.
- **Multi-Source Data Aggregation**: Effortlessly merge data from multiple CSV and JSON files for a unified view.
- **Spending Trend Analysis**: Visualizes monthly spending patterns and highlights significant fluctuates.
- **Anomaly Detection**: Identifies unusual spending behavior with severity ratings (Medium/High) using dynamic thresholds.
- **Professional Reporting**: Generates localized currency (₹) reports and exports them to clean, readable text files.
- **Flexible Configuration**: Fine-tune analysis parameters, target percentages, and detection rules via `config.json`.

---

## 🛠️ Technology Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Java 17 (LTS) |
| **Build System** | Maven |
| **Parsing** | OpenCSV, Jackson (JSON) |
| **Utilities** | Lombok (Boilerplate reduction) |
| **Logging** | SLF4J + Logback |
| **Testing** | JUnit 5 |

---

## 📂 Project Structure

```text
src/main/java/com/fiscalcheck/
├── model/           # Core Data Models (Transaction, Config, Category)
├── parser/          # Data Ingestion Logic (CSV, JSON)
├── service/         # Business Logic Layer (Analysis, Categorization)
├── report/          # Presentation Layer (Report Generation & Export)
├── util/            # Infrastructure Utilities (Config Loader, Validators)
└── App.java         # Application Entry Point
```

---

## 🚦 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### 1. Installation & Build
Clone the repository and build the executable JAR:
```bash
mvn clean package
```

### 2. Execution
Run the application using the generated JAR:
```bash
java -jar target/fiscal-check-1.0-SNAPSHOT.jar
```

---

## ⚙️ Configuration

The analysis engine is governed by `config.json`. You can adjust your financial goals and anomaly sensitivity here:

```json
{
  "targetNeedsPercent": 50.0,
  "targetWantsPercent": 30.0,
  "targetSavingsPercent": 20.0,
  "anomalyThresholdMultiplier": 2.0,
  "reportFileName": "report.txt",
  "logFileName": "logs/app.log"
}
```

---

## 🧪 Testing

The project includes a robust suite of unit tests to ensure reliability in parsing and analysis:
```bash
mvn test
```

---

## 📝 License
This project is licensed under the MIT License - see the LICENSE file for details.

---
*Developed by Niranjan*
