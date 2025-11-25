package com.jaestrada.introduccionapi.service;

import com.jaestrada.introduccionapi.dto.BranchDTO;
import com.jaestrada.introduccionapi.entity.Branch;
import com.jaestrada.introduccionapi.exception.BusinessException;
import com.jaestrada.introduccionapi.exception.ResourceNotFoundException;
import com.jaestrada.introduccionapi.repository.BranchRepository;
import com.jaestrada.introduccionapi.repository.SaleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BranchService {

    @Autowired
    private BranchRepository branchRepository;

    @Autowired
    private SaleRepository saleRepository;

    @Transactional
    public BranchDTO createBranch(BranchDTO branchDTO) {
        Branch branch = new Branch();
        branch.setName(branchDTO.getName());
        branch.setAddress(branchDTO.getAddress());
        branch.setPhone(branchDTO.getPhone());
        branch.setActive(true);
        
        Branch saved = branchRepository.save(branch);
        return convertToDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<BranchDTO> getAllBranches() {
        return branchRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BranchDTO getBranchById(Long id) {
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sucursal no encontrada con ID: " + id));
        return convertToDTO(branch);
    }

    @Transactional
    public BranchDTO updateBranch(Long id, BranchDTO branchDTO) {
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sucursal no encontrada con ID: " + id));
        
        branch.setName(branchDTO.getName());
        branch.setAddress(branchDTO.getAddress());
        branch.setPhone(branchDTO.getPhone());
        
        Branch updated = branchRepository.save(branch);
        return convertToDTO(updated);
    }

    @Transactional
    public void deleteBranch(Long id) {
        Branch branch = branchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sucursal no encontrada con ID: " + id));
        
        // Verificar si tiene ventas registradas
        List<?> sales = saleRepository.findByBranchBranchId(id);
        if (!sales.isEmpty()) {
            throw new BusinessException("No se puede eliminar la sucursal porque tiene ventas registradas");
        }
        
        branchRepository.delete(branch);
    }

    private BranchDTO convertToDTO(Branch branch) {
        BranchDTO dto = new BranchDTO();
        dto.setBranchId(branch.getBranchId());
        dto.setName(branch.getName());
        dto.setAddress(branch.getAddress());
        dto.setPhone(branch.getPhone());
        dto.setActive(branch.getActive());
        return dto;
    }
}
