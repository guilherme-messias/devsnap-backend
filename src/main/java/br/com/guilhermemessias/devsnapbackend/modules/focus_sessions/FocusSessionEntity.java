package br.com.guilhermemessias.devsnapbackend.modules.focus_sessions;

import br.com.guilhermemessias.devsnapbackend.modules.focus_sessions.enums.AiStatusFocusSession;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "focus_sessions")
@NoArgsConstructor
@Data
public class FocusSessionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    private AiStatusFocusSession ai_status;
}
