package Step2.Module2.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;

public record EmailMessageDto (
        @JsonProperty("to") String to,
        @JsonProperty("subject") String subject,
        @JsonProperty("body") String body
){
}
