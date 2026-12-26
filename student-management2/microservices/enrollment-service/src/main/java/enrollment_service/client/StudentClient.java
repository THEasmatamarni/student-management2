package enrollment_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/** Le nom "student-service" est cherche dans Eureka, puis LoadBalancer choisit une instance. */
@FeignClient(name = "student-service")
public interface StudentClient {

    @GetMapping("/api/students/{id}")
    RemoteStudent findStudent(@PathVariable("id") Long id);

    @GetMapping("/api/students/instance")
    RemoteInstance instance();

    @GetMapping("/api/students/simulation/{type}")
    RemoteStudent simulate(@PathVariable("type") String type, @RequestParam("attempt") int attempt);
}
