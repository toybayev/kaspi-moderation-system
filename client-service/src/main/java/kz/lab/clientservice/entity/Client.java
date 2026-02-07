package kz.lab.clientservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Entity
@Table(name = "clients")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Client {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name = "client_id", unique = true, nullable = false, length = 50)
    private String clientId;


    @Column(name = "name", nullable = false, length = 200)
    private String name;


    @Column(name = "email", nullable = false, length = 100)
    private String email;


    @Column(name = "phone", length = 20)
    private String phone;


    @Column(name = "vip_status")
    private Boolean vipStatus = false;


    @Column(name = "risk_level", length = 20)
    private String riskLevel = "low";


    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;


    @Column(name = "updated_at")
    private LocalDateTime updatedAt;


    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }


    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
