package com.example.patientservice.kafka;

import com.example.patientservice.model.Patient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import patient.events.PatientEvent;

@Service
public class KafkaProduces {

    private static final Logger log = LoggerFactory.getLogger(KafkaProduces.class);
    private final KafkaTemplate<String,byte[]> kafkaTemplate;
    public KafkaProduces(KafkaTemplate<String,byte[]> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendEvent(Patient patient){
        PatientEvent event = PatientEvent.newBuilder()
                .setPatientId(patient.getId().toString())
                .setName(patient.getName())
                .setEmail(patient.getEmail())
                .setEventType("PATIENT_CREATED")
                .build();

        try{
            log.info("Sending Patient Event to Kafka");
            kafkaTemplate.send("patient",event.toByteArray());
        }catch (Exception e){
            log.error("Errors sending PatientCreated Event {}",e.getMessage());
        }
    }
}
