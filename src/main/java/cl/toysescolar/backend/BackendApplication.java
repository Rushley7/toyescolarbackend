package cl.toysescolar.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@SpringBootApplication
public class BackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}

	@RestController
	static class HomeController {
		@GetMapping("/")
		public ResponseEntity<Map<String, Object>> root() {
			return ResponseEntity.ok(Map.of(
					"app", "ToysEscolar",
					"status", "ok",
					"swagger", "/swagger-ui.html"
			));
		}

		@GetMapping("/health")
		public Map<String, String> health() {
			return Map.of("status", "UP");
		}

		@GetMapping("/auth/debug")
		public Map<String, Object> debug(org.springframework.security.core.Authentication authentication) {
			java.util.List<String> auths = authentication == null ? java.util.List.of() : authentication.getAuthorities().stream().map(a -> a.getAuthority()).toList();
			String name = authentication == null ? null : authentication.getName();
			Object principal = authentication == null ? null : authentication.getPrincipal();
			return Map.of(
					"name", name,
					"authorities", auths,
					"principalClass", principal == null ? null : principal.getClass().getName()
			);
		}
	}

}
