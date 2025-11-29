package com.gt.eventapp.controller;

import java.io.ByteArrayOutputStream;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.gt.eventapp.Event;
import com.gt.eventapp.Participant;
import com.gt.eventapp.repository.EvenementRepository;
import com.gt.eventapp.repository.ParticipantRepository;
import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

@Controller
@RequestMapping("/participants")
public class ParticipantController {

    @Autowired
    private ParticipantRepository participantRepository;

    @Autowired
    private EvenementRepository evenementRepository;

    // Inscription via API REST (POST)
    @PostMapping("/inscrire/{eventId}")
    public ResponseEntity<String> inscrire(@PathVariable Long eventId, @RequestBody Participant participant) {
        Event evenement = evenementRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Événement non trouvé"));
        if (evenement.getParticipants().size() >= evenement.getNbPlaces()) {
            return ResponseEntity.badRequest().body("Plus de places disponibles");
        }
        participant.setEvenement(evenement);
        participantRepository.save(participant);
        return ResponseEntity.ok("Inscription réussie");
    }

    // Générer la liste des participants au format PDF (optionnel)
    @GetMapping("/pdf/{eventId}")
    public ResponseEntity<byte[]> generatePdf(@PathVariable Long eventId) throws Exception {
        Event evenement = evenementRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Événement non trouvé"));
        List<Participant> participants = evenement.getParticipants();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, out);
        document.open();
        document.add(new Paragraph("Liste des participants - " + evenement.getNom()));

        PdfPTable table = new PdfPTable(2);
        table.addCell("Nom");
        table.addCell("Email");
        for (Participant p : participants) {
            table.addCell(p.getNom());
            table.addCell(p.getEmail());
        }
        document.add(table);
        document.close();

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=participants.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(out.toByteArray());
    }

    // Afficher le formulaire d'inscription (GET)
    @GetMapping("/register/{eventId}")
    public String showRegistrationForm(@PathVariable Long eventId, Model model) {
        Event event = evenementRepository.findById(eventId)
            .orElseThrow(() -> new RuntimeException("Événement non trouvé"));
        Participant participant = new Participant();
        participant.setEvenement(event);
        model.addAttribute("participant", participant);
        return "register-form";
    }

    // Traiter l'inscription via formulaire (POST)
    @PostMapping("/register")
    public String handleRegistration(@ModelAttribute Participant participant, Model model) {
        Event event = evenementRepository.findById(participant.getEvenement().getId())
            .orElseThrow(() -> new RuntimeException("Événement non trouvé"));

        if (event.getParticipants().size() >= event.getNbPlaces()) {
            model.addAttribute("error", "Plus de places disponibles");
            model.addAttribute("participant", participant);
            return "register-form";
        }

        participant.setEvenement(event);
        Participant savedParticipant = participantRepository.save(participant);

        // Redirection vers page confirmation
        return "redirect:/participants/confirmation/" + savedParticipant.getId();
    }

    // Page confirmation inscription + lien PDF
    @GetMapping("/confirmation/{participantId}")
    public String showConfirmation(@PathVariable Long participantId, Model model) {
        Participant participant = participantRepository.findById(participantId)
            .orElseThrow(() -> new RuntimeException("Participant non trouvé"));

        // ✅ Formatage propre de la date côté Java
        String formattedDate = participant.getEvenement().getDate() != null
            ? participant.getEvenement().getDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            : "N/A";

        model.addAttribute("participant", participant);
        model.addAttribute("formattedDate", formattedDate);  // 👈 tu ajoutes ceci

        return "confirmation";
    }

    // Générer le PDF reçu individuel d'inscription
    @GetMapping("/pdf-receipt/{participantId}")
    public ResponseEntity<byte[]> generatePdfReceipt(@PathVariable Long participantId) throws Exception {
        Participant participant = participantRepository.findById(participantId)
            .orElseThrow(() -> new RuntimeException("Participant non trouvé"));
        Event evenement = participant.getEvenement();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, out);
        document.open();

        document.add(new Paragraph("Reçu d'inscription à l'événement"));
        document.add(new Paragraph("Nom : " + participant.getNom()));
        document.add(new Paragraph("Email : " + participant.getEmail()));
        document.add(new Paragraph("Événement : " + evenement.getNom()));
        document.add(new Paragraph("Date de l'événement : " + evenement.getDate().toString()));

        document.close();

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=inscription_" + participant.getNom() + ".pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(out.toByteArray());
    }
}
