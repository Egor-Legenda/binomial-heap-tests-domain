package edu.itmo.binomial;

class BinomialNode {
    int key;
    int degree;
    BinomialNode parent;
    BinomialNode child;
    BinomialNode sibling;

    BinomialNode(int key) {
        this.key = key;
    }
}
