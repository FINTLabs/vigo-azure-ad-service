package no.vigo.provisioning.qlik;

import com.microsoft.graph.models.extensions.Invitation;
import lombok.extern.slf4j.Slf4j;
import no.vigo.azure.ad.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Objects;

@Slf4j
@RestController
@RequestMapping(value = "/api/qlik/user")
public class QlikInvitationController {

    private final UserService userService;
    private final QlikUserService qlikUserService;
    private final JsonMapper jsonMapper;

    public QlikInvitationController(UserService userService, QlikUserService qlikUserService, JsonMapper jsonMapper) {
        this.userService = userService;
        this.qlikUserService = qlikUserService;
        this.jsonMapper = jsonMapper;
    }

    @GetMapping
    public ResponseEntity<List<JsonNode>> getMyUser(@RequestHeader(name = "x-upn") String upn) {
        List<JsonNode> usersByManager = userService.getUsersByManager(upn).stream()
                .map(user -> jsonMapper.readTree(String.valueOf(user)))
                .toList();
        return ResponseEntity.ok(usersByManager);
    }

    @PostMapping("/invite/{mail}")
    public ResponseEntity<Invitation> inviteUser(@PathVariable String mail) {
        Invitation invitation = qlikUserService.reInvite(mail);
        if (Objects.nonNull(invitation)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.badRequest().build();
    }
}
