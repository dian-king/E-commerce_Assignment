package auca.ac.rw.restfullApiAssignment.repository;

import auca.ac.rw.restfullApiAssignment.modal.ecommerce.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
}
