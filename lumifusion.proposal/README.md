# LUMIFUSION - Proposal Template Language Validator

## Overview
This validator checks proposal templates for correct usage of placeholders using a custom DSL (Domain-Specific Language). The language is designed to ensure that all required placeholders are present and correctly formatted in proposal documents.

## Key Features

- Validates placeholders such as `[Name]`, `[Address]`, `[VatNumber]`, `[ProposalNumber]`, `[Date]`, `[Link]`, `[Value (money)]`, and others.
- Supports page breaks and ellipsis for template structure.
- Ensures placeholders follow the required syntax and constraints.
- Helps maintain consistency and correctness in proposal templates.

## Prerequisites

- ANTLR4 installed on your system.
- Java Development Kit (JDK) 8 or higher.

## Build Instructions

Generate the lexer and parser from the grammar file:

```sh
antlr4 ProposalLanguage.g4
```

Compile the generated Java files:

```sh
javac ProposalLanguage*.java
```

## Usage

You can validate your proposal template files using the ANTLR parser:

```sh
antlr4-parse ProposalLanguage.g4 document -gui your_template.txt
```

This command will display a parse tree visualization of your template, allowing you to verify that all placeholders are valid and correctly formatted.
