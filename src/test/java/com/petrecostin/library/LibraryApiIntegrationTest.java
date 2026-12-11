package com.petrecostin.library;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.petrecostin.library.book.BookRepository;
import com.petrecostin.library.loan.LoanRepository;
import com.petrecostin.library.member.MemberRepository;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
class LibraryApiIntegrationTest {

    private static final Instant START = Instant.parse("2026-12-01T10:00:00Z");

    @TestConfiguration
    static class ClockOverride {
        @Bean
        @Primary
        MutableClock testClock() {
            return new MutableClock(START);
        }
    }

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired MutableClock clock;
    @Autowired LoanRepository loans;
    @Autowired BookRepository books;
    @Autowired MemberRepository members;

    @BeforeEach
    void reset() {
        loans.deleteAll();
        books.deleteAll();
        members.deleteAll();
        clock.set(START);
    }

    // ---------- helpers ----------

    private ResultActions postJson(String url, String body) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private long id(ResultActions result) throws Exception {
        JsonNode node = json.readTree(result.andReturn().getResponse().getContentAsString());
        return node.get("id").asLong();
    }

    private long createBook(String isbn, String title, int copies) throws Exception {
        return id(postJson("/api/books", """
                {"isbn":"%s","title":"%s","author":"Liviu Rebreanu","publishedYear":1930,"totalCopies":%d}
                """.formatted(isbn, title, copies)).andExpect(status().isCreated()));
    }

    private long createMember(String email) throws Exception {
        return id(postJson("/api/members", """
                {"name":"Ana Popescu","email":"%s"}
                """.formatted(email)).andExpect(status().isCreated()));
    }

    private ResultActions borrow(long bookId, long memberId) throws Exception {
        return postJson("/api/loans", """
                {"bookId":%d,"memberId":%d}
                """.formatted(bookId, memberId));
    }

    // ---------- books ----------

    @Test
    void createsAndFetchesBook() throws Exception {
        long bookId = createBook("9789734600001", "Ion", 2);
        mvc.perform(get("/api/books/" + bookId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Ion"))
                .andExpect(jsonPath("$.availableCopies").value(2));
    }

    @Test
    void rejectsInvalidBookWithFieldErrors() throws Exception {
        postJson("/api/books", """
                {"isbn":"abc","title":"","author":"X","totalCopies":0}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.isbn").exists())
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.totalCopies").exists());
    }

    @Test
    void rejectsDuplicateIsbn() throws Exception {
        createBook("9789734600001", "Ion", 1);
        postJson("/api/books", """
                {"isbn":"9789734600001","title":"Copy","author":"X","totalCopies":1}
                """).andExpect(status().isConflict());
    }

    @Test
    void searchesBooksWithPagination() throws Exception {
        createBook("9789734600001", "Ion", 1);
        createBook("9789734600002", "Padurea spanzuratilor", 1);
        createBook("9789734600003", "Ciuleandra", 1);

        mvc.perform(get("/api/books").param("q", "ion"))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("Ion"));

        mvc.perform(get("/api/books").param("size", "2").param("page", "0"))
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Ciuleandra"));
    }

    @Test
    void unknownBookReturnsProblemDetail404() throws Exception {
        mvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Book with id 999 was not found"));
    }

    @Test
    void cannotReduceCopiesBelowLoanedCount() throws Exception {
        long bookId = createBook("9789734600001", "Ion", 2);
        borrow(bookId, createMember("a@x.ro")).andExpect(status().isCreated());
        borrow(bookId, createMember("b@x.ro")).andExpect(status().isCreated());

        mvc.perform(put("/api/books/" + bookId).contentType(MediaType.APPLICATION_JSON).content("""
                {"isbn":"9789734600001","title":"Ion","author":"Liviu Rebreanu","totalCopies":1}
                """)).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void cannotDeleteBookWithLoanHistory() throws Exception {
        long bookId = createBook("9789734600001", "Ion", 1);
        borrow(bookId, createMember("a@x.ro"));
        mvc.perform(delete("/api/books/" + bookId)).andExpect(status().isConflict());

        long unused = createBook("9789734600002", "Ciuleandra", 1);
        mvc.perform(delete("/api/books/" + unused)).andExpect(status().isNoContent());
    }

    // ---------- members ----------

    @Test
    void rejectsDuplicateMemberEmailIgnoringCase() throws Exception {
        createMember("ana@example.com");
        postJson("/api/members", """
                {"name":"Other","email":"ANA@example.com"}
                """).andExpect(status().isConflict());
    }

    // ---------- loans ----------

    @Test
    void borrowingDecrementsAvailableCopiesAndSetsDueDate() throws Exception {
        long bookId = createBook("9789734600001", "Ion", 2);
        long memberId = createMember("ana@example.com");

        borrow(bookId, memberId)
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.loanedOn").value("2026-12-01"))
                .andExpect(jsonPath("$.dueOn").value("2026-12-15"))
                .andExpect(jsonPath("$.bookTitle").value("Ion"));

        mvc.perform(get("/api/books/" + bookId)).andExpect(jsonPath("$.availableCopies").value(1));
    }

    @Test
    void cannotBorrowWhenNoCopiesLeft() throws Exception {
        long bookId = createBook("9789734600001", "Ion", 1);
        borrow(bookId, createMember("a@x.ro")).andExpect(status().isCreated());
        borrow(bookId, createMember("b@x.ro"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail").value("No copies of 'Ion' are available"));
    }

    @Test
    void cannotBorrowSameBookTwice() throws Exception {
        long bookId = createBook("9789734600001", "Ion", 5);
        long memberId = createMember("a@x.ro");
        borrow(bookId, memberId).andExpect(status().isCreated());
        borrow(bookId, memberId).andExpect(status().isConflict());
    }

    @Test
    void enforcesMaximumActiveLoans() throws Exception {
        long memberId = createMember("a@x.ro");
        for (int i = 1; i <= 3; i++) {
            borrow(createBook("978973460000" + i, "Book " + i, 1), memberId)
                    .andExpect(status().isCreated());
        }
        borrow(createBook("9789734600009", "Book 4", 1), memberId)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void returningLateChargesFeeAndRestoresCopy() throws Exception {
        long bookId = createBook("9789734600001", "Ion", 1);
        long loanId = id(borrow(bookId, createMember("a@x.ro")));

        clock.advanceDays(21); // due after 14 days, so 7 days late
        postJson("/api/loans/" + loanId + "/return", "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.returnedOn").value("2026-12-22"))
                .andExpect(jsonPath("$.lateFee").value(3.5));

        mvc.perform(get("/api/books/" + bookId)).andExpect(jsonPath("$.availableCopies").value(1));
        postJson("/api/loans/" + loanId + "/return", "").andExpect(status().isConflict());
    }

    @Test
    void overdueMembersCannotBorrowAndAppearInOverdueList() throws Exception {
        long memberId = createMember("a@x.ro");
        borrow(createBook("9789734600001", "Ion", 1), memberId);

        clock.advanceDays(15);
        mvc.perform(get("/api/loans/overdue"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].overdue").value(true));

        borrow(createBook("9789734600002", "Ciuleandra", 1), memberId)
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void listsMemberLoansWithActiveFilter() throws Exception {
        long memberId = createMember("a@x.ro");
        long first = id(borrow(createBook("9789734600001", "Ion", 1), memberId));
        borrow(createBook("9789734600002", "Ciuleandra", 1), memberId);
        postJson("/api/loans/" + first + "/return", "");

        mvc.perform(get("/api/members/" + memberId + "/loans"))
                .andExpect(jsonPath("$", hasSize(2)));
        mvc.perform(get("/api/members/" + memberId + "/loans").param("activeOnly", "true"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].bookTitle").value("Ciuleandra"));
    }
}
