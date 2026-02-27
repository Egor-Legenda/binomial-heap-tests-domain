package edu.itmo.binomial;

public enum Checkpoint {
    M_START,
    M_TAKE_H1,
    M_TAKE_H2,
    M_APPEND_H1,
    M_APPEND_H2,
    M_DONE,
    U_START,
    U_COMPARE_DEG,
    U_MOVE,
    U_SKIP_THREE_DEG,
    U_LINK_NEXT_UNDER_CURR,
    U_LINK_CURR_UNDER_NEXT,
    U_DONE,
    E_START,
    E_SCAN_ROOT,
    E_FOUND_MIN,
    E_REVERSE_CHILDREN,
    E_UNION_CHILDREN,
    E_DONE
}
