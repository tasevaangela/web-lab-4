package mk.ukim.finki.wp.lab.repository;

import mk.ukim.finki.wp.lab.model.Registration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    List<Registration> findAllByUsername(String username);

    List<Registration> findAllByWorkshop_Id(Long workshopId);

    boolean existsByUsernameAndWorkshop_Id(String username, Long workshopId);
}
