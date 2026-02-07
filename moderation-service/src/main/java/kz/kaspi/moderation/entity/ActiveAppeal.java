package kz.kaspi.moderation.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Entity
@Table(name = "active_appeals",
        indexes = {
                @Index(name = "idx_client_category", columnList = "client_id, category")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_client_category", columnNames = {"client_id", "category"})
        }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActiveAppeal {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name = "appeal_id", nullable = false, unique = true, length = 100)
    private String appealId;


    @Column(name = "client_id", nullable = false, length = 50)
    private String clientId;


    @Column(name = "category", nullable = false, length = 50)
    private String category;


    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;


}
