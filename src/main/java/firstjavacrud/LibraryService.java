package firstjavacrud;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * All library rules live here, so the web page and the REST API behave the same.
 */
@Service
public class LibraryService {

    /** A student may have at most this many books at once. */
    public static final int MAX_LOANS = 3;

    /** -> HTTP 404 */
    public static class NotFoundException extends RuntimeException {
        public NotFoundException(String message) {
            super(message);
        }
    }

    /** -> HTTP 409 (request is valid but conflicts with the current state) */
    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) {
            super(message);
        }
    }

    private final BookRepository books;
    private final StudentRepository students;

    public LibraryService(BookRepository books, StudentRepository students) {
        this.books = books;
        this.students = students;
    }

    // ---------- Books ----------

    public List<Book> listBooks(String title) {
        if (title == null || title.isBlank()) {
            return books.findAll();
        }
        return books.findByTitleContainingIgnoreCase(title.trim());
    }

    public Book getBook(Long id) {
        return books.findById(id)
                .orElseThrow(() -> new NotFoundException("Book " + id + " not found"));
    }

    public Book createBook(Book book) {
        book.setId(null);
        book.setCheckedOutBy(null);
        book.setCheckedOutDate(null);
        return books.save(book);
    }

    public Book updateBook(Long id, String title, String author) {
        Book book = getBook(id);
        book.setTitle(title);
        book.setAuthor(author);
        return books.save(book);
    }

    public void deleteBook(Long id) {
        Book book = getBook(id);
        if (book.getCheckedOutBy() != null) {
            throw new ConflictException("Book '" + book.getTitle()
                    + "' is checked out by " + book.getCheckedOutBy().getName()
                    + " and cannot be deleted");
        }
        books.delete(book);
    }

    // ---------- Students ----------

    public List<Student> listStudents() {
        return students.findAll();
    }

    public Student getStudent(Long id) {
        return students.findById(id)
                .orElseThrow(() -> new NotFoundException("Student " + id + " not found"));
    }

    public Student createStudent(Student student) {
        student.setId(null);
        return students.save(student);
    }

    public Student updateStudent(Long id, String name, String email) {
        Student student = getStudent(id);
        student.setName(name);
        student.setEmail(email);
        return students.save(student);
    }

    public void deleteStudent(Long id) {
        Student student = getStudent(id);
        if (books.countByCheckedOutBy(student) > 0) {
            throw new ConflictException(student.getName()
                    + " still has books checked out. Return them first.");
        }
        students.delete(student);
    }

    public List<Book> booksOf(Long studentId) {
        return books.findByCheckedOutBy(getStudent(studentId));
    }

    // ---------- Loans ----------

    @Transactional
    public Book checkout(Long bookId, Long studentId) {
        Book book = getBook(bookId);
        Student student = getStudent(studentId);

        if (book.getCheckedOutBy() != null) {
            throw new ConflictException("'" + book.getTitle() + "' is already checked out by "
                    + book.getCheckedOutBy().getName());
        }
        if (books.countByCheckedOutBy(student) >= MAX_LOANS) {
            throw new ConflictException(student.getName() + " already has "
                    + MAX_LOANS + " books checked out (the maximum)");
        }

        book.setCheckedOutBy(student);
        book.setCheckedOutDate(LocalDate.now());
        return books.save(book);
    }

    @Transactional
    public Book returnBook(Long bookId) {
        Book book = getBook(bookId);
        if (book.getCheckedOutBy() == null) {
            throw new ConflictException("'" + book.getTitle() + "' is not checked out");
        }
        book.setCheckedOutBy(null);
        book.setCheckedOutDate(null);
        return books.save(book);
    }
}
