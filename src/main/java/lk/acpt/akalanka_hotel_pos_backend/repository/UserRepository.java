package lk.acpt.akalanka_hotel_pos_backend.repository;

import lk.acpt.akalanka_hotel_pos_backend.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByUsernameAndIdNot(String username, Long id);

    @Query("""
            select u from User u
            where (:search is null
                   or lower(u.fullName) like lower(concat('%', :search, '%'))
                   or lower(u.username) like lower(concat('%', :search, '%')))
            """)
    Page<User> search(@Param("search") String search, Pageable pageable);
}
