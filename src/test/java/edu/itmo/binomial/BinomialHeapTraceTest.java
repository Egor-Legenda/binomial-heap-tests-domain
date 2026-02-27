package edu.itmo.binomial;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Трассировка биномиальной кучи")
public class BinomialHeapTraceTest {

    private static class TraceRecorder implements Trace {
        private final List<Checkpoint> hits = new ArrayList<>();

        @Override
        public void hit(Checkpoint point) {
            hits.add(point);
        }

        List<Checkpoint> hits() {
            return hits;
        }
    }

    @Test
    @DisplayName("Объединение двух одиночных деревьев")
    void traceUnionSingleNodes() {
        BinomialHeap a = new BinomialHeap();
        a.insert(10);
        BinomialHeap b = new BinomialHeap();
        b.insert(20);

        TraceRecorder trace = new TraceRecorder();
        a.setTrace(trace);
        a.union(b);

        List<Checkpoint> expected = List.of(
                Checkpoint.M_START,
                Checkpoint.M_TAKE_H1,
                Checkpoint.M_APPEND_H2,
                Checkpoint.M_DONE,
                Checkpoint.U_START,
                Checkpoint.U_COMPARE_DEG,
                Checkpoint.U_LINK_NEXT_UNDER_CURR,
                Checkpoint.U_DONE
        );
        assertEquals(expected, trace.hits());
    }

    @Test
    @DisplayName("Объединение с разными степенями корней")
    void traceUnionDifferentDegrees() {
        BinomialHeap a = new BinomialHeap();
        a.insert(10);
        a.insert(30); // дерево степени 1
        BinomialHeap b = new BinomialHeap();
        b.insert(5); // дерево степени 0

        TraceRecorder trace = new TraceRecorder();
        a.setTrace(trace);
        a.union(b);

        List<Checkpoint> expected = List.of(
                Checkpoint.M_START,
                Checkpoint.M_TAKE_H2,
                Checkpoint.M_APPEND_H1,
                Checkpoint.M_DONE,
                Checkpoint.U_START,
                Checkpoint.U_COMPARE_DEG,
                Checkpoint.U_MOVE,
                Checkpoint.U_DONE
        );
        assertEquals(expected, trace.hits());
    }

    @Test
    @DisplayName("Пропуск связывания при трех одинаковых степенях")
    void traceUnionSkipThreeSameDegree() {
        BinomialHeap a = new BinomialHeap();
        a.insert(10);
        a.insert(20);
        a.insert(30);
        BinomialHeap b = new BinomialHeap();
        b.insert(11);
        b.insert(21);
        b.insert(31);

        TraceRecorder trace = new TraceRecorder();
        a.setTrace(trace);
        a.union(b);

        assertTrue(trace.hits().contains(Checkpoint.U_SKIP_THREE_DEG));
    }

    @Test
    @DisplayName("Связывание текущего под следующий корень в начале списка")
    void traceUnionLinkCurrUnderNextAtHead() {
        BinomialHeap a = new BinomialHeap();
        a.insert(20);
        BinomialHeap b = new BinomialHeap();
        b.insert(10);

        TraceRecorder trace = new TraceRecorder();
        a.setTrace(trace);
        a.union(b);

        List<Checkpoint> expected = List.of(
                Checkpoint.M_START,
                Checkpoint.M_TAKE_H1,
                Checkpoint.M_APPEND_H2,
                Checkpoint.M_DONE,
                Checkpoint.U_START,
                Checkpoint.U_COMPARE_DEG,
                Checkpoint.U_LINK_CURR_UNDER_NEXT,
                Checkpoint.U_DONE
        );
        assertEquals(expected, trace.hits());
    }

    @Test
    @DisplayName("Связывание текущего под следующий корень после продвижения")
    void traceUnionLinkCurrUnderNextWithPrev() {
        BinomialHeap a = new BinomialHeap();
        a.insert(10);
        a.insert(20);
        a.insert(30);
        BinomialHeap b = new BinomialHeap();
        b.insert(5);
        b.insert(6);

        TraceRecorder trace = new TraceRecorder();
        a.setTrace(trace);
        a.union(b);

        int moveIndex = trace.hits().indexOf(Checkpoint.U_MOVE);
        int linkIndex = trace.hits().indexOf(Checkpoint.U_LINK_CURR_UNDER_NEXT);
        assertTrue(moveIndex >= 0 && linkIndex > moveIndex);
    }

    @Test
    @DisplayName("Объединение с пустой кучей использует хвост первого списка")
    void traceMergeAppendRestH1WhenSecondEmpty() {
        BinomialHeap a = new BinomialHeap();
        a.insert(10);
        BinomialHeap b = new BinomialHeap();

        TraceRecorder trace = new TraceRecorder();
        a.setTrace(trace);
        a.union(b);

        List<Checkpoint> expected = List.of(
                Checkpoint.M_START,
                Checkpoint.M_APPEND_H1,
                Checkpoint.M_DONE,
                Checkpoint.U_START,
                Checkpoint.U_DONE
        );
        assertEquals(expected, trace.hits());
    }

    @Test
    @DisplayName("Слияние списков корней выбирает h2 и дописывает остаток h2")
    void traceMergeTakeH2AndAppendRestH2() {
        BinomialHeap a = new BinomialHeap();
        a.insert(1);
        a.insert(2);
        BinomialHeap b = new BinomialHeap();
        b.insert(10);
        b.insert(20);
        b.insert(30);

        TraceRecorder trace = new TraceRecorder();
        a.setTrace(trace);
        a.union(b);

        assertTrue(trace.hits().contains(Checkpoint.M_TAKE_H2));
        assertTrue(trace.hits().contains(Checkpoint.M_APPEND_H2));
    }

    @Test
    @DisplayName("findMin возвращает null для пустой кучи")
    void findMinReturnsNullForEmptyHeap() {
        BinomialHeap heap = new BinomialHeap();

        assertNull(heap.findMin());
    }

    @Test
    @DisplayName("findMin не обновляет минимум если меньше нет")
    void findMinKeepsHeadWhenNoSmallerRoot() {
        BinomialHeap heap = new BinomialHeap();
        heap.insert(10);
        heap.insert(20); // дерево степени 1, ключ 10
        heap.insert(5);  // добавляется корень степени 0 с ключом 5

        assertEquals(5, heap.findMin());
    }

    @Test
    @DisplayName("findMin обновляет минимум при обходе корней")
    void findMinUpdatesMinimumWhileScanningRoots() {
        BinomialHeap heap = new BinomialHeap();
        heap.insert(50);
        heap.insert(5);  // дерево степени 1, ключ 5
        heap.insert(40); // добавляется корень степени 0 с ключом 40

        assertEquals(5, heap.findMin());
    }

    @Test
    @DisplayName("isEmpty возвращает true для пустой и false после вставки")
    void isEmptyReflectsHeapState() {
        BinomialHeap heap = new BinomialHeap();
        assertTrue(heap.isEmpty());

        heap.insert(1);
        assertFalse(heap.isEmpty());
    }

    @Test
    @DisplayName("Слияние списков заканчивается хвостом h2 после цикла")
    void traceMergeAppendRestH2AfterLoop() {
        BinomialHeap a = new BinomialHeap();
        a.insert(10);
        a.insert(20);
        a.insert(30); // 3 узла -> корни степеней 0 и 1
        BinomialHeap b = new BinomialHeap();
        b.insert(1);
        b.insert(2);
        b.insert(3);
        b.insert(4);
        b.insert(5);
        b.insert(6);
        b.insert(7); // 7 узлов -> корни степеней 0,1,2

        TraceRecorder trace = new TraceRecorder();
        a.setTrace(trace);
        a.union(b);

        int takeH1 = trace.hits().indexOf(Checkpoint.M_TAKE_H1);
        int takeH2 = trace.hits().indexOf(Checkpoint.M_TAKE_H2);
        int appendRestH2 = trace.hits().indexOf(Checkpoint.M_APPEND_H2);
        assertTrue(takeH1 >= 0 && takeH2 >= 0 && appendRestH2 > takeH1 && appendRestH2 > takeH2);
    }

    @Test
    @DisplayName("Слияние списков дописывает остаток h2 при h1 исчерпании")
    void traceMergeAppendRestH2WhenH1Exhausted() {
        BinomialHeap a = new BinomialHeap();
        a.insert(10);
        a.insert(20);
        a.insert(30); // корни степеней 0 и 1
        BinomialHeap b = new BinomialHeap();
        b.insert(1);
        b.insert(2);
        b.insert(3);
        b.insert(4); // один корень степени 2

        TraceRecorder trace = new TraceRecorder();
        a.setTrace(trace);
        a.union(b);

        List<Checkpoint> expected = List.of(
                Checkpoint.M_START,
                Checkpoint.M_TAKE_H1,
                Checkpoint.M_TAKE_H1,
                Checkpoint.M_APPEND_H2,
                Checkpoint.M_DONE,
                Checkpoint.U_START,
                Checkpoint.U_COMPARE_DEG,
                Checkpoint.U_MOVE,
                Checkpoint.U_COMPARE_DEG,
                Checkpoint.U_MOVE,
                Checkpoint.U_DONE
        );
        assertEquals(expected, trace.hits());
    }

    @Test
    @DisplayName("mergeRootLists дописывает остаток h2 (через reflection)")
    void traceMergeAppendRestH2ViaReflection() throws Exception {
        BinomialHeap heap = new BinomialHeap();
        BinomialNode h1 = new BinomialNode(1);
        h1.degree = 0;
        BinomialNode h2 = new BinomialNode(2);
        h2.degree = 1;
        BinomialNode h2next = new BinomialNode(3);
        h2next.degree = 2;
        h2.sibling = h2next;

        TraceRecorder trace = new TraceRecorder();
        heap.setTrace(trace);

        Method method = BinomialHeap.class.getDeclaredMethod("mergeRootLists",
                BinomialNode.class, BinomialNode.class);
        method.setAccessible(true);
        BinomialNode result = (BinomialNode) method.invoke(heap, h1, h2);

        assertEquals(h1, result);
        assertTrue(trace.hits().contains(Checkpoint.M_APPEND_H2));
    }

    @Test
    @DisplayName("Слияние списков с размерами 5 и 10 дописывает остаток h2")
    void traceMergeAppendRestH2WithSizesFiveAndTen() {
        BinomialHeap a = new BinomialHeap();
        for (int i = 1; i <= 5; i++) {
            a.insert(i);
        }
        BinomialHeap b = new BinomialHeap();
        for (int i = 10; i < 20; i++) {
            b.insert(i);
        }

        TraceRecorder trace = new TraceRecorder();
        a.setTrace(trace);
        a.union(b);

        List<Checkpoint> expectedPrefix = List.of(
                Checkpoint.M_START,
                Checkpoint.M_TAKE_H1,
                Checkpoint.M_TAKE_H2,
                Checkpoint.M_TAKE_H1,
                Checkpoint.M_APPEND_H2,
                Checkpoint.M_DONE
        );
        assertEquals(expectedPrefix, trace.hits().subList(0, expectedPrefix.size()));
    }

    @Test
    @DisplayName("Извлечение минимума возвращает элементы по возрастанию")
    void extractMinReturnsSortedOrder() {
        BinomialHeap heap = new BinomialHeap();
        heap.insert(10);
        heap.insert(3);
        heap.insert(7);
        heap.insert(1);
        heap.insert(8);

        List<Integer> extracted = new ArrayList<>();
        Integer value;
        while ((value = heap.extractMin()) != null) {
            extracted.add(value);
        }

        assertEquals(List.of(1, 3, 7, 8, 10), extracted);
    }
}
