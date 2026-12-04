package ru.itmo.gymbro.matching.adapter.out.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import ru.itmo.gymbro.matching.application.port.out.UserSnapshot;

import java.util.Set;

@FeignClient(name = "identity-service")
public interface IdentityClient {

    @GetMapping("/internal/v1/users/{id}")
    UserSnapshot getSnapshot(@PathVariable("id") long id);

    @GetMapping("/internal/v1/users/active-ids")
    Set<Long> activeUserIds(@RequestParam("ids") Set<Long> ids);
}
