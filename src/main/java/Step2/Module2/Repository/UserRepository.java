package Step2.Module2.Repository;

import Step2.Module2.Models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRepository extends JpaRepository <User, Long> {


    List<User> findByEmail(String email);

    List<User> findByName(String name);

    List<User> findByAge(int age);

    @Query("""
        SELECT u FROM User u
        WHERE LOWER(u.name) LIKE LOWER(CONCAT('%', :query, '%'))
           OR LOWER(u.email) LIKE LOWER(CONCAT('%', :query, '%'))
    """)
    List<User> findByNameOrEmailContaining(@Param("query") String query);
}
