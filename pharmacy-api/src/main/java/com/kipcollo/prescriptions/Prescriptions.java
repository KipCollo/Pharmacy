package com.kipcollo.prescriptions;

import com.kipcollo.user.Users;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder

@Entity
@Table(name = "prescriptions")
public class Prescriptions extends Base{

    @Lob
    private byte[] image;
    private PrescriptionStatus status;
    @ManyToOne
    private Users user;
    @OneToMany(mappedBy = "prescriptions",orphanRemoval = true, cascade = CascadeType.ALL)
    private List<PrescriptionItem> prescriptionItem;
    private LocalDateTime uploadedAt;

}
