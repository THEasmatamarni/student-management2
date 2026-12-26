package api_gateway;

import org.springframework.cloud.client.discovery.ReactiveDiscoveryClient;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

/** Informations utiles au frontend : utilisateur connecte et services vus par Eureka. */
@RestController
@RequestMapping("/api/platform")
public class PlatformController {

    public record CurrentUser(String username, List<String> roles) {
    }

    public record ServiceStatus(String name, List<Integer> ports) {
    }

    private final ReactiveDiscoveryClient discoveryClient;

    public PlatformController(ReactiveDiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
    }

    @GetMapping("/me")
    public CurrentUser me(Authentication authentication) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
        return new CurrentUser(authentication.getName(), roles);
    }

    @GetMapping("/services")
    public Flux<ServiceStatus> services() {
        return discoveryClient.getServices()
                .flatMap(name -> discoveryClient.getInstances(name)
                        .map(instance -> instance.getPort())
                        .collectSortedList()
                        .map(ports -> new ServiceStatus(name.toLowerCase(), ports)));
    }
}
