package firstjavacrud;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON REST API. Status codes: 200, 201, 204, 400, 404 (and 409 for rule conflicts).
 */
@RestController
@RequestMapping("/api")
public class LibraryApiController {

    private final LibraryService library;

    @Value("${app.student-id:YOUR_STUDENT_ID}")
    private String studentId;

    public LibraryApiController(LibraryService library) {
        this.library = library;
    }

    // ---------- Info ----------

    @GetMapping("/info")
    public Map<String, Object> info() {
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("application", "Library - students check out books");
        info.put("version", "1.0.0");
        info.put("studentId", studentId);
        info.put("maxLoansPerStudent", LibraryService.MAX_LOANS);
        info.put("totalBooks", library.listBooks(null).size());
        info.put("totalStudents", library.listStudents().size());
        return info;
    }

    // ---------- Books ----------

    // GET /api/books  or  GET /api/books?title=java
    @GetMapping("/books")
    public List<Book> getBooks(@RequestParam(required = false) String title) {
        return library.listBooks(title);
    }

    @GetMapping("/books/{id}")
    public Book getBook(@PathVariable Long id) {
        return library.getBook(id);
    }

    @PostMapping("/books")
    public ResponseEntity<Book> createBook(@Valid @RequestBody Book book) {
        Book saved = library.createBook(book);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    // Updates title and author only. Use checkout/return to change the loan.
    @PutMapping("/books/{id}")
    public Book updateBook(@PathVariable Long id, @Valid @RequestBody Book book) {
        return library.updateBook(id, book.getTitle(), book.getAuthor());
    }

    @DeleteMapping("/books/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBook(@PathVariable Long id) {
        library.deleteBook(id);
    }

    // ---------- Checkout / return ----------

    // POST /api/books/1/checkout?studentId=2
    @PostMapping("/books/{id}/checkout")
    public Book checkout(@PathVariable Long id, @RequestParam Long studentId) {
        return library.checkout(id, studentId);
    }

    @PostMapping("/books/{id}/return")
    public Book returnBook(@PathVariable Long id) {
        return library.returnBook(id);
    }

    // ---------- Students ----------

    @GetMapping("/students")
    public List<Student> getStudents() {
        return library.listStudents();
    }

    @GetMapping("/students/{id}")
    public Student getStudent(@PathVariable Long id) {
        return library.getStudent(id);
    }

    // Books this student currently has checked out
    @GetMapping("/students/{id}/books")
    public List<Book> getStudentBooks(@PathVariable Long id) {
        return library.booksOf(id);
    }

    @PostMapping("/students")
    public ResponseEntity<Student> createStudent(@Valid @RequestBody Student student) {
        Student saved = library.createStudent(student);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @PutMapping("/students/{id}")
    public Student updateStudent(@PathVariable Long id, @Valid @RequestBody Student student) {
        return library.updateStudent(id, student.getName(), student.getEmail());
    }

    @DeleteMapping("/students/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable Long id) {
        library.deleteStudent(id);
    }
}
