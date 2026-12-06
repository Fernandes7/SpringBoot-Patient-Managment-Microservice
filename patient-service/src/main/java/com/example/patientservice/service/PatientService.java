package com.example.patientservice.service;

import com.example.patientservice.dto.PatientRequestDto;
import com.example.patientservice.dto.PatientResponseDto;
import com.example.patientservice.exception.EmailAlreadyExistException;
import com.example.patientservice.exception.PatientNotFoundException;
import com.example.patientservice.grpc.BillingServiceGrpcClient;
import com.example.patientservice.kafka.KafkaProduces;
import com.example.patientservice.mapper.PatientMapper;
import com.example.patientservice.model.Patient;
import com.example.patientservice.repository.PatientRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class PatientService {
    private final PatientRepository patientRepository;
    private final BillingServiceGrpcClient  billingServiceGrpcClient;
    private final KafkaProduces kafkaProduces;

    public PatientService(PatientRepository patientRepository, BillingServiceGrpcClient billingServiceGrpcClient,KafkaProduces kafkaProduces) {
        this.billingServiceGrpcClient = billingServiceGrpcClient;
        this.patientRepository = patientRepository;
        this.kafkaProduces = kafkaProduces;
    }

    public List<PatientResponseDto> getPatients(){
        List<Patient> patients = patientRepository.findAll();
        return patients.stream().map(PatientMapper::toDto).toList();
    }

    public PatientResponseDto savePatient(PatientRequestDto patientRequestDto){
        String email = patientRequestDto.getEmail();
        if(patientRepository.existsByEmail(patientRequestDto.getEmail())){
            throw new EmailAlreadyExistException("The email "+email+" is already exist");
        }
        Patient patient = patientRepository.save(PatientMapper.toEntity(patientRequestDto));
        billingServiceGrpcClient.createBillingAccount(patient.getId().toString(),patient.getName(),patient.getEmail());
        kafkaProduces.sendEvent(patient);
        return PatientMapper.toDto(patient);
    }

    public PatientResponseDto updatePatient(UUID id, PatientRequestDto patientRequestDto){
        Patient existingPatient = patientRepository.findById(id).orElseThrow( () -> new PatientNotFoundException("Hey Patient not found with ID:" + id));
        String email = patientRequestDto.getEmail();
        if(patientRepository.existsByEmail(email)){
            throw new EmailAlreadyExistException("The email "+email+" is already exist");
        }
        Patient patient = patientRepository.save(PatientMapper.toUpdate(existingPatient,patientRequestDto));
        return PatientMapper.toDto(patient);
    }

    public void deletePatient(UUID id){
        patientRepository.deleteById(id);
    }
}
