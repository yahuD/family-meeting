package com.familymeeting.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "family_members", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"familyId", "userId"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FamilyMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "family_id", nullable = false)
    private Long familyId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(length = 16)
    @Builder.Default
    private String role = "member";  // admin / member

    @Column(name = "member_role", length = 32)
    @Builder.Default
    private String memberRole = "other";  // dad/mom/child1/child2/child3/other

    @Column(length = 32)
    private String name;

    @Column(name = "avatar_url", length = 512)
    private String avatarUrl;

    @Builder.Default
    private Integer points = 0;

    @Column(name = "joined_at")
    @Builder.Default
    private LocalDateTime joinedAt = LocalDateTime.now();
}
