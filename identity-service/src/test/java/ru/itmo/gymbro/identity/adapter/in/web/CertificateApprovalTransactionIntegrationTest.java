package ru.itmo.gymbro.identity.adapter.in.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import ru.itmo.gymbro.AbstractIntegrationTest;
import ru.itmo.gymbro.identity.adapter.out.persistence.CertificateEntity;
import ru.itmo.gymbro.identity.adapter.out.persistence.CertificateRepository;
import ru.itmo.gymbro.identity.adapter.out.persistence.UserEntity;
import ru.itmo.gymbro.identity.adapter.out.persistence.UserRepository;
import ru.itmo.gymbro.identity.adapter.out.security.JwtTokenService;
import ru.itmo.gymbro.identity.application.port.out.UserStore;
import ru.itmo.gymbro.identity.domain.CertificateStatus;
import ru.itmo.gymbro.identity.domain.Role;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;

class CertificateApprovalTransactionIntegrationTest extends AbstractIntegrationTest {

    @MockitoSpyBean
    private CertificateRepository certificates;
    @Autowired
    private UserRepository users;
    @Autowired
    private UserStore accounts;
    @Autowired
    private JwtTokenService tokens;

    @Test
    @DisplayName("Сбой при сохранении решения откатывает и смену роли")
    void failedDecisionRollsBackRoleChange() {
        UserEntity author = users.save(UserEntity.register("rollback@cert.test", "hash"));
        long id = certificates.save(CertificateEntity.submit(author.getId(), 3, "https://files.test/a.pdf")).getId();
        doThrow(new DataAccessResourceFailureException("Сбой базы при сохранении решения"))
                .when(certificates).save(argThat(certificate -> certificate.getStatus() == CertificateStatus.APPROVED));
        String admin = tokens.issue(accounts.findByEmail("admin@gymbro.local").orElseThrow()).accessToken();

        client.post().uri("/api/v1/certificates/" + id + "/approve")
                .header("Authorization", "Bearer " + admin)
                .exchange().expectStatus().is5xxServerError();

        assertThat(users.findById(author.getId()).orElseThrow().getRole()).isEqualTo(Role.USER);
        assertThat(certificates.findById(id).orElseThrow().getStatus()).isEqualTo(CertificateStatus.PENDING);
    }
}
