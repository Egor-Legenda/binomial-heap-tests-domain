package edu.itmo.binomial;

public class BinomialHeap {

    private BinomialNode head;
    private Trace trace;

    public BinomialHeap() {
        this(null);
    }

    public BinomialHeap(Trace trace) {
        this.trace = trace;
    }

    public void setTrace(Trace trace) {
        this.trace = trace;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public void insert(int key) {
        BinomialHeap temp = new BinomialHeap();
        temp.head = new BinomialNode(key);
        union(temp);
    }

    public Integer findMin() {
        if (head == null) {
            return null;
        }
        BinomialNode min = head;
        BinomialNode current = head.sibling;
        while (current != null) {
            if (current.key < min.key) {
                min = current;
            }
            current = current.sibling;
        }
        return min.key;
    }

    public Integer extractMin() {
        hit(Checkpoint.E_START);
        if (head == null) {
            hit(Checkpoint.E_DONE);
            return null;
        }
        BinomialNode minPrev = null;
        BinomialNode min = head;
        BinomialNode prev = null;
        BinomialNode current = head;
        while (current != null) {
            hit(Checkpoint.E_SCAN_ROOT);
            if (current.key < min.key) {
                min = current;
                minPrev = prev;
            }
            prev = current;
            current = current.sibling;
        }
        hit(Checkpoint.E_FOUND_MIN);
        if (minPrev == null) {
            head = min.sibling;
        } else {
            minPrev.sibling = min.sibling;
        }
        BinomialNode reversedChildren = reverseChildren(min.child);
        hit(Checkpoint.E_REVERSE_CHILDREN);
        BinomialHeap temp = new BinomialHeap();
        temp.head = reversedChildren;
        hit(Checkpoint.E_UNION_CHILDREN);
        union(temp);
        hit(Checkpoint.E_DONE);
        return min.key;
    }

    public void union(BinomialHeap other) {
        BinomialNode newHead = mergeRootLists(this.head, other.head);
        this.head = null;
        other.head = null;
        hit(Checkpoint.U_START);
        if (newHead == null) {
            hit(Checkpoint.U_DONE);
            return;
        }
        BinomialNode prev = null;
        BinomialNode curr = newHead;
        BinomialNode next = curr.sibling;
        while (next != null) {
            hit(Checkpoint.U_COMPARE_DEG);
            if (curr.degree != next.degree
                    || (next.sibling != null && next.sibling.degree == curr.degree)) {
                if (next.sibling != null && next.sibling.degree == curr.degree) {
                    hit(Checkpoint.U_SKIP_THREE_DEG);
                } else {
                    hit(Checkpoint.U_MOVE);
                }
                prev = curr;
                curr = next;
            } else if (curr.key <= next.key) {
                hit(Checkpoint.U_LINK_NEXT_UNDER_CURR);
                curr.sibling = next.sibling;
                link(next, curr);
            } else {
                hit(Checkpoint.U_LINK_CURR_UNDER_NEXT);
                if (prev == null) {
                    newHead = next;
                } else {
                    prev.sibling = next;
                }
                link(curr, next);
                curr = next;
            }
            next = curr.sibling;
        }
        this.head = newHead;
        hit(Checkpoint.U_DONE);
    }

    private BinomialNode mergeRootLists(BinomialNode h1, BinomialNode h2) {
        hit(Checkpoint.M_START);
        if (h1 == null) {
            if (h2 != null) {
                hit(Checkpoint.M_APPEND_H2);
            }
            hit(Checkpoint.M_DONE);
            return h2;
        }
        if (h2 == null) {
            hit(Checkpoint.M_APPEND_H1);
            hit(Checkpoint.M_DONE);
            return h1;
        }
        BinomialNode headMerged;
        BinomialNode tail;
        if (h1.degree <= h2.degree) {
            hit(Checkpoint.M_TAKE_H1);
            headMerged = h1;
            h1 = h1.sibling;
        } else {
            hit(Checkpoint.M_TAKE_H2);
            headMerged = h2;
            h2 = h2.sibling;
        }
        tail = headMerged;
        while (h1 != null && h2 != null) {
            if (h1.degree <= h2.degree) {
                hit(Checkpoint.M_TAKE_H1);
                tail.sibling = h1;
                h1 = h1.sibling;
            } else {
                hit(Checkpoint.M_TAKE_H2);
                tail.sibling = h2;
                h2 = h2.sibling;
            }
            tail = tail.sibling;
        }
        if (h1 != null) {
            hit(Checkpoint.M_APPEND_H1);
            tail.sibling = h1;
        } else if (h2 != null) {
            hit(Checkpoint.M_APPEND_H2);
            tail.sibling = h2;
        }
        hit(Checkpoint.M_DONE);
        return headMerged;
    }

    private void link(BinomialNode child, BinomialNode parent) {
        child.parent = parent;
        child.sibling = parent.child;
        parent.child = child;
        parent.degree++;
    }

    private BinomialNode reverseChildren(BinomialNode child) {
        BinomialNode prev = null;
        BinomialNode current = child;
        while (current != null) {
            BinomialNode next = current.sibling;
            current.parent = null;
            current.sibling = prev;
            prev = current;
            current = next;
        }
        return prev;
    }

    private void hit(Checkpoint point) {
        if (trace != null) {
            trace.hit(point);
        }
    }
}
