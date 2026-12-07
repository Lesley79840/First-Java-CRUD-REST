package firstjavacrud;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Web page (Thymeleaf). Each action redirects back to "/" with a
 * success or error message.
 */
@Controller
public class BookController {

    private final LibraryService library;

    public BookController(LibraryService library) {
        this.library = library;
    }

    // READ - Show the library
    @GetMapping("/")
    public String home(Model model) {
        List<Book> books = library.listBooks(null);

        // how many books each student currently has
        Map<Long, Long> loanCounts = books.stream()
                .filter(b -> b.getCheckedOutBy() != null)
                .collect(Collectors.groupingBy(b -> b.getCheckedOutBy().getId(),
                        Collectors.counting()));

        model.addAttribute("books", books);
        model.addAttribute("students", library.listStudents());
        model.addAttribute("loanCounts", loanCounts);
        model.addAttribute("maxLoans", LibraryService.MAX_LOANS);
        return "index";
    }

    // ---------- Books ----------

    @PostMapping("/add")
    public String addBook(@RequestParam String title,
                          @RequestParam String author,
                          RedirectAttributes flash) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        library.createBook(book);
        flash.addFlashAttribute("message", "Book added: " + title);
        return "redirect:/";
    }

    @PostMapping("/update/{id}")
    public String updateBook(@PathVariable Long id,
                             @RequestParam String title,
                             @RequestParam String author,
                             RedirectAttributes flash) {
        try {
            library.updateBook(id, title, author);
            flash.addFlashAttribute("message", "Book updated");
        } catch (LibraryService.NotFoundException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id, RedirectAttributes flash) {
        try {
            library.deleteBook(id);
            flash.addFlashAttribute("message", "Book deleted");
        } catch (LibraryService.NotFoundException | LibraryService.ConflictException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    // ---------- Students ----------

    @PostMapping("/students/add")
    public String addStudent(@RequestParam String name,
                             @RequestParam String email,
                             RedirectAttributes flash) {
        Student student = new Student();
        student.setName(name);
        student.setEmail(email);
        library.createStudent(student);
        flash.addFlashAttribute("message", "Student added: " + name);
        return "redirect:/";
    }

    @PostMapping("/students/delete/{id}")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes flash) {
        try {
            library.deleteStudent(id);
            flash.addFlashAttribute("message", "Student deleted");
        } catch (LibraryService.NotFoundException | LibraryService.ConflictException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    // ---------- Checkout / return ----------

    @PostMapping("/checkout/{bookId}")
    public String checkout(@PathVariable Long bookId,
                           @RequestParam Long studentId,
                           RedirectAttributes flash) {
        try {
            Book book = library.checkout(bookId, studentId);
            flash.addFlashAttribute("message", "'" + book.getTitle() + "' checked out to "
                    + book.getCheckedOutBy().getName());
        } catch (LibraryService.NotFoundException | LibraryService.ConflictException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/return/{bookId}")
    public String returnBook(@PathVariable Long bookId, RedirectAttributes flash) {
        try {
            Book book = library.returnBook(bookId);
            flash.addFlashAttribute("message", "'" + book.getTitle() + "' returned");
        } catch (LibraryService.NotFoundException | LibraryService.ConflictException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }
}
