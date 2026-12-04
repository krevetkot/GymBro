package ru.itmo.gymbro.identity.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;
import ru.itmo.gymbro.identity.adapter.in.web.dto.ChangeRoleRequest;
import ru.itmo.gymbro.identity.adapter.in.web.dto.RegisterUserRequest;
import ru.itmo.gymbro.identity.adapter.in.web.dto.UpdateUserRequest;
import ru.itmo.gymbro.identity.adapter.in.web.dto.UserResponse;
import ru.itmo.gymbro.identity.application.port.in.UserUseCases;
import ru.itmo.gymbro.shared.web.PageResponses;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Пользователи", description = "Учётные записи. Ответы не содержат пароль.")
@ApiResponse(responseCode = "400", description = "Некорректные поля или параметры запроса")
@ApiResponse(responseCode = "401", description = "Требуется действительный Bearer-токен")
@ApiResponse(responseCode = "403", description = "Недостаточно прав")
@RequiredArgsConstructor
class UserController {

    private final UserUseCases users;

    @PostMapping
    @Operation(summary = "Зарегистрировать пользователя",
            description = "Только ADMIN (супервайзер) создаёт активного пользователя. "
                    + "Роль USER или ADMIN; если не указана — USER. Роль TRAINER выдаётся только "
                    + "одобрением сертификата.")
    @ApiResponse(responseCode = "201", description = "Пользователь создан; Location содержит адрес записи")
    @ApiResponse(responseCode = "409", description = "Email уже занят")
    Mono<ResponseEntity<UserResponse>> register(@Valid @RequestBody RegisterUserRequest request) {
        return users.register(request.getEmail(), request.getPassword(), request.getRole())
                .map(UserResponse::from)
                .map(response -> ResponseEntity.created(URI.create("/api/v1/users/" + response.getId())).body(response));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить пользователя", description = "Свою запись или любую запись для ADMIN.")
    @ApiResponse(responseCode = "200", description = "Пользователь найден")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    Mono<UserResponse> getById(@PathVariable @Positive long id) {
        return users.getById(id).map(UserResponse::from);
    }

    @GetMapping
    @Operation(summary = "Получить страницу пользователей",
            description = "Только ADMIN. page начинается с 0; size по умолчанию 20, максимум 50. "
                    + "Общее количество — в X-Total-Count.")
    @ApiResponse(responseCode = "200", description = "Страница пользователей",
            headers = @Header(name = "X-Total-Count", description = "Общее количество пользователей",
                    schema = @Schema(type = "integer", format = "int64")))
    Mono<ResponseEntity<List<UserResponse>>> getPage(@ParameterObject Pageable pageable) {
        return users.getPage(pageable).map(page -> PageResponses.withTotalCount(page.map(UserResponse::from)));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Изменить email или пароль",
            description = "Поля, отсутствующие в запросе или равные null, сохраняют прежние значения. "
                    + "Свою запись может изменить пользователь, любую — ADMIN.")
    @ApiResponse(responseCode = "200", description = "Пользователь обновлён")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    @ApiResponse(responseCode = "409", description = "Email уже занят")
    Mono<UserResponse> update(@PathVariable @Positive long id, @Valid @RequestBody UpdateUserRequest request) {
        return users.update(id, request.getEmail(), request.getPassword()).map(UserResponse::from);
    }

    @PatchMapping("/{id}/role")
    @Operation(summary = "Назначить роль",
            description = "Только ADMIN. Можно назначить USER или ADMIN (так же снимается роль TRAINER); "
                    + "TRAINER выдаётся только одобрением сертификата. "
                    + "Свою роль менять нельзя, чтобы в системе не пропал последний администратор. "
                    + "Права сужаются сразу; новые права появятся в токене после повторного входа.")
    @ApiResponse(responseCode = "200", description = "Роль изменена")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    @ApiResponse(responseCode = "409", description = "Попытка изменить собственную роль")
    Mono<UserResponse> changeRole(@PathVariable @Positive long id, @Valid @RequestBody ChangeRoleRequest request) {
        return users.changeRole(id, request.role()).map(UserResponse::from);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить пользователя",
            description = "Свою запись может удалить пользователь, любую — ADMIN. "
                    + "Учётная запись помечается удалённой и больше не доступна через API. "
                    + "Связанные данные сохраняются в сервисах-владельцах.")
    @ApiResponse(responseCode = "204", description = "Пользователь удалён")
    @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    @ApiResponse(responseCode = "409", description = "Удалению препятствуют связанные данные")
    Mono<ResponseEntity<Void>> delete(@PathVariable @Positive long id) {
        return users.delete(id).thenReturn(ResponseEntity.noContent().build());
    }
}
