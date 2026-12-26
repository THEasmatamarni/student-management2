package enrollment_service.query;

import java.util.List;

/** Une liste seule perd le type de ses elements en JSON quand elle passe par Axon Server. */
public record EnrollmentList(List<EnrollmentView> items) {
}
