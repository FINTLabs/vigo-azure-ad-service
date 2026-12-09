package no.vigo.azure.ad;

import lombok.extern.slf4j.Slf4j;
import no.vigo.Props;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Slf4j
@RestController
@RequestMapping(value = "/api/user")
public class UserController {

    private final UserService userService;
    private final Props props;
    private final JsonMapper jsonMapper;


    public UserController(UserService userService, Props props, JsonMapper jsonMapper) {
        this.userService = userService;
        this.props = props;
        this.jsonMapper = jsonMapper;
    }

    @GetMapping
    public ResponseEntity<List<JsonNode>> getMyUser(@RequestHeader(name = "x-upn") String upn) {
        List<JsonNode> usersByManager = userService.getUsersByManager(props.getQlikUsersOwner()).stream()
                .map(user -> jsonMapper.readTree(String.valueOf(user)))
                .toList();
        return ResponseEntity.ok(usersByManager);
    }
}
