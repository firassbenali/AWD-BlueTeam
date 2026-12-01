package tn.esprit.reservationservice;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class ReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullReservationAndContractLifecycle() throws Exception {
        String reservationJson = """
                {
                  "clientId": 1,
                  "vehicleId": 10,
                  "dateDebut": "2026-12-10",
                  "dateFin": "2026-12-15",
                  "agenceDepartId": 1,
                  "agenceRetourId": 1,
                  "assuranceId": 2,
                  "montant": 450.00
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservationJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"))
                .andExpect(jsonPath("$.montant").value(450.00))
                .andReturn();

        JsonNode createdNode = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long reservationId = createdNode.get("id").asLong();

        // Overlapping reservation on same vehicle should fail with 409 Conflict
        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reservationJson))
                .andExpect(status().isConflict());

        // Get by ID
        mockMvc.perform(get("/api/reservations/" + reservationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clientId").value(1));

        // Confirm reservation
        mockMvc.perform(patch("/api/reservations/" + reservationId + "/confirm"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("CONFIRMEE"));

        // Create rental contract
        String contractJson = """
                {
                  "reservationId": %d,
                  "terms": "Standard rental terms",
                  "kilometrageDepart": 12000,
                  "etatDepart": "Bon état"
                }
                """.formatted(reservationId);

        MvcResult contractResult = mockMvc.perform(post("/api/contracts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(contractJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kilometrageDepart").value(12000))
                .andReturn();

        long contractId = objectMapper.readTree(contractResult.getResponse().getContentAsString()).get("id").asLong();

        // Reservation should now be EN_COURS
        mockMvc.perform(get("/api/reservations/" + reservationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("EN_COURS"));

        // Record vehicle return
        String returnJson = """
                {
                  "kilometrageRetour": 12450,
                  "etatRetour": "Bon état, plein fait"
                }
                """;

        mockMvc.perform(patch("/api/contracts/" + contractId + "/return")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(returnJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kilometrageRetour").value(12450));

        // Reservation should now be TERMINEE
        mockMvc.perform(get("/api/reservations/" + reservationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("TERMINEE"));
    }

    @Test
    void cancelReservationAndRejectInvalidDates() throws Exception {
        String invalidDates = """
                {
                  "clientId": 2,
                  "vehicleId": 20,
                  "dateDebut": "2026-12-20",
                  "dateFin": "2026-12-15",
                  "agenceDepartId": 1,
                  "agenceRetourId": 1,
                  "montant": 200.00
                }
                """;

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidDates))
                .andExpect(status().isBadRequest());

        String validReservation = """
                {
                  "clientId": 2,
                  "vehicleId": 21,
                  "dateDebut": "2026-12-10",
                  "dateFin": "2026-12-12",
                  "agenceDepartId": 1,
                  "agenceRetourId": 2,
                  "montant": 180.00
                }
                """;

        MvcResult res = mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validReservation))
                .andExpect(status().isCreated())
                .andReturn();

        long id = objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(patch("/api/reservations/" + id + "/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("ANNULEE"));
    }
}
