package enrollment_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/** URL volontairement fausse : scenario "erreur reseau". */
@FeignClient(name = "wrong-url", url = "${app.demo.wrong-url}")
public interface WrongUrlClient {

    @GetMapping("/api/students/1")
    RemoteStudent call();
}
