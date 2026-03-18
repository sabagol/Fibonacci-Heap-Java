# High-Performance Fibonacci Heap (Java)

## Project Overview

This repository contains a rigorous Java implementation of a Fibonacci Heap, a specialized priority queue that offers superior amortized performance for many key operations. Unlike standard binary heaps, this implementation uses a "lazy" approach to consolidation, making it ideal for algorithms like Dijkstra’s or Prim’s.

## Key Technical Features

* **Amortized Efficiency:** Optimized for $O(1)$ amortized time for ```Insert```, ```DecreaseKey```, and ```Meld``` operations.

* **Successive Linking:** Implemented a robust consolidation logic using an auxiliary rank-tracking array to maintain the heap structure during ```DeleteMin```.

* **Cascading Cuts:** Engineered precise cascading cut logic to maintain the structural integrity and the $O(\log n)$ bound on node ranks.

* **Empirical Analysis:** Accompanied by a detailed research report validating the theoretical $O(N + C - L)$ relationship between heap size, cuts, and links.

## Technical Stack

* **Language:** Java (OOP).

* **Concepts:** Amortized Analysis, Circular Doubly-Linked Lists, Potential Functions.

## File Structure

* ```FibonacciHeap.java```: The core data structure containing HeapNode logic and heap maintenance methods[cite: 487, 488, 548].

* ```experiments_and_documentation.pdf```: Comprehensive analysis of runtime growth across different operational sequences[cite: 432, 440, 464].

## Experimental Results

The implementation was tested across millions of operations, demonstrating that as heap size ($n$) triples, the runtime scales linearly ($O(n)$) for insertion-heavy sequences, confirming optimal amortized performance.

## Author

Saba Golbandi