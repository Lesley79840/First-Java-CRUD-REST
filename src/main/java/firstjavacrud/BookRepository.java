package firstjavacrud;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByTitleContainingIgnoreCase(String title);

    List<Book> findByCheckedOutBy(Student student);

    long countByCheckedOutBy(Student student);
}
