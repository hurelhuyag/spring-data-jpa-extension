package io.github.hurelhuyag.jpa;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@Sql(statements = {
"""
INSERT INTO exampleRef(id,name) VALUES(1, 'ref1'),(2, 'ref2'),(3,'ref3'),(4,'ref4');
""",
"""
INSERT INTO exampleData(id,name,type,createdAt, ref_id) 
VALUES
    (1,'name1', 0, '2020-01-01T01:01:01', 2),
    (2,'name2', 1, '2020-01-01T01:02:01', 3),
    (3,'name3', 1, '2020-01-01T01:03:01', 4),
    (4,'name3', 0, '2020-01-01T01:04:01', 1),
    (5,'name3', 1, '2020-01-01T01:05:01', 2);
""",
"""
INSERT INTO exampleChild(id,parent_id,name) 
VALUES (1, 1, 'child1'),(2, 1, 'child2'),(3, 2, 'child3');
""",
"""
INSERT INTO exampleGrandChild(id,parent_id,name) 
VALUES (1, 1, 'child11'),(2, 1, 'child22'),(3, 2, 'child33');
"""
})
@DataJpaTest
public class ExampleDataRepositoryTest {

    @Autowired
    ExampleDataRepository exampleDataRepository;

    @Test
    void test0() {
        var r = exampleDataRepository.findAll();
        assertThat(r).hasSize(5);
    }

    @Test
    void testEqStr() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("name", Expr.EQ, "name1")), "ExampleData.withAll", Pageable.unpaged());
        assertThat(r.getContent()).hasSize(1);
    }

    @Test
    void testEqStr_list() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("name", Expr.EQ, "name1")), "ExampleData.withAll", Sort.unsorted());
        assertThat(r).hasSize(1);
    }

    @Test
    void testEqInt() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("id", Expr.EQ, 1)), "ExampleData.withAll", Pageable.unpaged());
        assertThat(r.getContent()).hasSize(1);
    }

    @Test
    void testEqInt_list() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("id", Expr.EQ, 1)), "ExampleData.withAll", Sort.unsorted());
        assertThat(r).hasSize(1);
    }

    @Test
    void testEqEnum() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("type", Expr.EQ, ExampleData.Type.A)), "ExampleData.withAll", Pageable.unpaged());
        assertThat(r.getContent()).hasSize(2);
    }

    @Test
    void testEqEnum_list() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("type", Expr.EQ, ExampleData.Type.A)), "ExampleData.withAll", Sort.unsorted());
        assertThat(r).hasSize(2);
    }

    @Test
    void testInStr() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("name", Expr.IN, List.of("name1", "name2"))), "ExampleData.withAll", Pageable.unpaged());
        assertThat(r.getContent()).hasSize(2);
    }

    @Test
    void testInStr_list() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("name", Expr.IN, List.of("name1", "name2"))), "ExampleData.withAll", Sort.unsorted());
        assertThat(r).hasSize(2);
    }

    @Test
    void testInMultiplePredicate() {
        var r = exampleDataRepository.findAll(
            Criteria.builder()
                .eq(ExampleData_.NAME, "name3")
                .eq(ExampleData_.TYPE, ExampleData.Type.A)
                .gte(ExampleData_.CREATED_AT, LocalDateTime.of(2020, 1, 1, 1, 2, 1))
                .build(),
            ExampleData_.GRAPH_EXAMPLE_DATA_WITH_ALL,
            Pageable.unpaged()
        );
        assertThat(r.getContent()).hasSize(1);
    }

    @Test
    void testInMultiplePredicate_list() {
        var r = exampleDataRepository.findAll(
            Criteria.builder()
                .eq(ExampleData_.NAME, "name3")
                .eq(ExampleData_.TYPE, ExampleData.Type.A)
                .gte(ExampleData_.CREATED_AT, LocalDateTime.of(2020, 1, 1, 1, 2, 1))
                .build(),
            ExampleData_.GRAPH_EXAMPLE_DATA_WITH_ALL,
            Sort.unsorted()
        );
        assertThat(r).hasSize(1);
    }

    @Test
    void testLTE() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("createdAt", Expr.LTE, LocalDateTime.of(2020, 1, 1, 1, 2, 1))), "ExampleData.withAll", Pageable.unpaged());
        assertThat(r.getContent()).hasSize(2);
    }

    @Test
    void testLTE_list() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("createdAt", Expr.LTE, LocalDateTime.of(2020, 1, 1, 1, 2, 1))), "ExampleData.withAll", Sort.unsorted());
        assertThat(r).hasSize(2);
    }

    @Test
    void testLT() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("createdAt", Expr.LT, LocalDateTime.of(2020, 1, 1, 1, 2, 1))), "ExampleData.withAll", Pageable.unpaged());
        assertThat(r.getContent()).hasSize(1);
    }

    @Test
    void testLT_list() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("createdAt", Expr.LT, LocalDateTime.of(2020, 1, 1, 1, 2, 1))), "ExampleData.withAll", Sort.unsorted());
        assertThat(r).hasSize(1);
    }

    @Test
    void testJoin() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("ref.id", Expr.EQ, 3)), "ExampleData.withAll", Pageable.unpaged());
        System.out.println("before get size");
        var size = r.getContent().size();
        System.out.println("after get size. size is: " + size);
        assertThat(size).isEqualTo(1);
    }

    @Test
    void testJoin_list() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("ref.id", Expr.EQ, 3)), "ExampleData.withAll", Sort.unsorted());
        System.out.println("before get size");
        var size = r.size();
        System.out.println("after get size. size is: " + size);
        assertThat(size).isEqualTo(1);
    }

    @Test
    void testJoin2() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("children.id", Expr.EQ, 3)), "ExampleData.withAll", Pageable.unpaged());
        assertThat(r.getContent()).hasSize(1);
    }

    @Test
    void testJoin2_list() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("children.id", Expr.EQ, 3)), "ExampleData.withAll", Sort.unsorted());
        assertThat(r).hasSize(1);
    }

    /**
     * A filter through a collection answers each root once, however many elements match: data 1 has two
     * children named child*, data 2 one. A join would have returned data 1 twice -- and on a page, a duplicate
     * is a row missing off the end and a count that is wrong.
     */
    @Test
    void testCollectionFilterDoesNotDuplicateRoots() {
        var page = exampleDataRepository.findAll(List.of(new Criteria("children.name", Expr.LIKE, "child%")), "ExampleData.withAll", PageRequest.of(0, 10));
        assertThat(page.getContent()).extracting(ExampleData::getId).containsExactlyInAnyOrder(1, 2);
        assertThat(page.getTotalElements()).isEqualTo(2);

        var list = exampleDataRepository.findAll(List.of(new Criteria("children.name", Expr.LIKE, "child%")), "ExampleData.withAll", Sort.unsorted());
        assertThat(list).extracting(ExampleData::getId).containsExactlyInAnyOrder(1, 2);
    }

    /** Two filters through the same collection ask for one element satisfying both, as a join would have. */
    @Test
    void testFiltersOnTheSameCollectionMatchTheSameElement() {
        var same = exampleDataRepository.findAll(
            List.of(new Criteria("children.id", Expr.EQ, 1), new Criteria("children.name", Expr.EQ, "child1")),
            "ExampleData.withAll", Sort.unsorted()
        );
        assertThat(same).extracting(ExampleData::getId).containsExactly(1);

        var different = exampleDataRepository.findAll(
            List.of(new Criteria("children.id", Expr.EQ, 1), new Criteria("children.name", Expr.EQ, "child2")),
            "ExampleData.withAll", Sort.unsorted()
        );
        assertThat(different).isEmpty();
    }

    /** A collection filter beside a plain one: the plain one stays on the root, the other becomes the EXISTS. */
    @Test
    void testCollectionFilterCombinesWithRootFilter() {
        var r = exampleDataRepository.findAll(
            List.of(new Criteria("children.name", Expr.LIKE, "child%"), new Criteria("name", Expr.EQ, "name2")),
            "ExampleData.withAll", Sort.unsorted()
        );
        assertThat(r).extracting(ExampleData::getId).containsExactly(2);
    }

    @Test
    void testJoinNested_list() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("children.children.id", Expr.EQ, 3)), "ExampleData.withAll", Sort.unsorted());
        assertThat(r).hasSize(1);
    }

    @Test
    void testJoin3() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("id", Expr.EQ, 1)), "ExampleData.withChildren", Pageable.unpaged());
        //assertThat(r.getContent()).hasSize(1);
        var size = r.getContent().size();
        assertThat(size).isEqualTo(1);
    }

    @Test
    void testJoin3_list() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("id", Expr.EQ, 1)), "ExampleData.withChildren", Sort.unsorted());
        //assertThat(r.getContent()).hasSize(1);
        var size = r.size();
        assertThat(size).isEqualTo(1);
    }

    @Test
    void testSortByNestedPath() {
        // Regression: sorting by a dotted association path (ref.name) must navigate joins,
        // not be treated as a single literal attribute name on the root entity.
        var r = exampleDataRepository.findAll(List.of(), "ExampleData.withAll", PageRequest.of(0, 10, Sort.by("ref.name").descending()));
        var content = r.getContent();
        assertThat(content).hasSize(5);
        // ref ids in insert order: 2,3,4,1,2 -> ref names ref2,ref3,ref4,ref1,ref2.
        // Sorted by ref.name desc, the first row must be the one referencing ref4.
        assertThat(content.get(0).getRef().getName()).isEqualTo("ref4");
        assertThat(content.get(content.size() - 1).getRef().getName()).isEqualTo("ref1");
    }

    /**
     * Sorting must not filter. The association is optional, so following it with an inner join drops every row
     * that has none -- out of the page and out of the total -- which is a filter wearing an order's clothes.
     * <p>
     * The class fixture gives every row a ref, so nothing above would notice. This one adds a row without.
     */
    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
    @Sql(statements =
        "INSERT INTO exampleData(id,name,type,createdAt,ref_id) VALUES (6,'name6',1,'2020-01-01T01:06:01',NULL)")
    void testSortByNestedPathKeepsRowsWithNoAssociation() {
        var r = exampleDataRepository.findAll(List.of(), "ExampleData.withAll", Sort.by("ref.name"), 20);

        assertThat(r).hasSize(6);
        assertThat(r).extracting("id").contains(6);
    }

    /** The same, through the paged overload, where a dropped row also makes the total wrong. */
    @Test
    @SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
    @Sql(statements =
        "INSERT INTO exampleData(id,name,type,createdAt,ref_id) VALUES (6,'name6',1,'2020-01-01T01:06:01',NULL)")
    void testSortByNestedPathKeepsRowsWithNoAssociation_paged() {
        var r = exampleDataRepository.findAll(List.of(), "ExampleData.withAll", PageRequest.of(0, 10, Sort.by("ref.name")));

        assertThat(r.getTotalElements()).isEqualTo(6);
        assertThat(r.getContent()).hasSize(6);
    }

    @Test
    void testSortByNestedPath_list() {
        var r = exampleDataRepository.findAll(List.of(), "ExampleData.withAll", Sort.by("ref.name").descending(), 10);
        assertThat(r).hasSize(5);
        assertThat(r.get(0).getRef().getName()).isEqualTo("ref4");
        assertThat(r.get(r.size() - 1).getRef().getName()).isEqualTo("ref1");
    }

    @Test
    void testWithCountQuery() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("name", Expr.EQ, "name3")), "ExampleData.withAll", PageRequest.of(0, 2));
        assertThat(r.getContent()).hasSize(2);
        assertThat(r.getTotalElements()).isEqualTo(3);
    }

    @Test
    void testWithCountQueryNextPage() {
        var r = exampleDataRepository.findAll(List.of(new Criteria("name", Expr.EQ, "name3")), null, PageRequest.of(1, 2));
        assertThat(r.getContent()).hasSize(1);
        assertThat(r.getTotalElements()).isEqualTo(3);
    }

    /** A LIKE without a value is a mistake in the filter, and the error says which one rather than a bare NPE. */
    @Test
    void testLikeWithoutValueNamesTheAttribute() {
        var filters = List.of(new Criteria("name", Expr.LIKE, null));
        assertThatThrownBy(() -> exampleDataRepository.findAll(filters, null, Sort.unsorted()))
            .isInstanceOf(NullPointerException.class)
            .hasMessage("LIKE needs a value: name");
    }

    @Test
    void testFindSliceHasNext() {
        var r = exampleDataRepository.findSlice(List.of(new Criteria("name", Expr.EQ, "name3")), "ExampleData.withAll", PageRequest.of(0, 2));
        assertThat(r.getContent()).hasSize(2);
        assertThat(r.hasNext()).isTrue();
    }

    @Test
    void testFindSliceLastPage() {
        var r = exampleDataRepository.findSlice(List.of(new Criteria("name", Expr.EQ, "name3")), null, PageRequest.of(1, 2));
        assertThat(r.getContent()).hasSize(1);
        assertThat(r.hasNext()).isFalse();
    }

    @Test
    void testFindSliceExactlyPageSize() {
        // 3 matching rows, pageSize=3 -> last page, hasNext must be false even though page is full.
        var r = exampleDataRepository.findSlice(List.of(new Criteria("name", Expr.EQ, "name3")), null, PageRequest.of(0, 3));
        assertThat(r.getContent()).hasSize(3);
        assertThat(r.hasNext()).isFalse();
    }

    @Test
    void testFindSliceUnpaged() {
        var r = exampleDataRepository.findSlice(List.of(), "ExampleData.withAll", Pageable.unpaged());
        assertThat(r.getContent()).hasSize(5);
        assertThat(r.hasNext()).isFalse();
    }
}
