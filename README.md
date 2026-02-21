# Project: Datenmanagement Assignments (Aufgabe1, Aufgabe2, Aufgabe3)

Overview

This repository contains three Java assignments (Maven project) that explore database modeling, query strategies and performance benchmarking using PostgreSQL:

- `org.Aufgabe1` — horizontal vs vertical schema transformations and benchmarks.
  - Generates synthetic horizontal table `h`, converts to vertical tables, merges into `v_all`, creates views and runs simple query benchmarks. Produces CSV benchmark outputs and contains small toy examples and helper notebooks.

- `org.Aufgabe2` — sparse matrix multiplication approaches and benchmarking.
  - Implements three approaches: local in-memory multiplication, SQL join-based multiplication, and array-based dot-product in PostgreSQL. Exports timings to CSV.

- `org.Aufgabe3` — XML (DBLP) parsing, tree/edge model construction and XPath-accelerator experiments.
  - Parses DBLP-like XML files, loads a node/edge model into PostgreSQL, creates accelerator tables and functions (`accel`, `accel_optimized`, `accel_single_axis_ff30`) and runs benchmarks comparing edge-model traversal vs. accelerator approaches. Outputs CSV results and includes small dataset files under `src/main/java/org/Aufgabe3/my_small_bib`.

Prerequisites

- Java 11+ and Maven
- PostgreSQL server (databases used by default: `Datenmanagement_1`, `Datenmanagement_2`, `Datenmanagement_3`)
- PostgreSQL JDBC driver (the project already depends on it via `pom.xml`)