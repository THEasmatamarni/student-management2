package enrollment_service.client;

/** Ce que renvoie course-service (les autres champs sont ignores). */
public record RemoteCourse(Long idCourse, String name, String code) {
}
