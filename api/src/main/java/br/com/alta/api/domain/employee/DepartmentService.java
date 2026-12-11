package br.com.alta.api.domain.employee;

import br.com.alta.api.infra.exception.ConstraintException;
import br.com.alta.api.infra.exception.ObjectNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public DepartmentResponseDTO findById(UUID id) {
        return toResponseDTO(findEntityById(id));
    }

    @Transactional(readOnly = true)
    public Department findEntityById(UUID id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Departamento com ID " + id + " não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponseDTO> findAll() {
        return departmentRepository.findAll().stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional
    public DepartmentResponseDTO create(DepartmentRequestDTO dto) {
        if (departmentRepository.existsByNameIgnoreCase(dto.name())) {
            throw new ConstraintException("Departamento já cadastrado.");
        }

        Department department = new Department(null, dto.name(), true);
        Department saved = departmentRepository.save(department);
        return toResponseDTO(saved);
    }

    private DepartmentResponseDTO toResponseDTO(Department department) {
        return new DepartmentResponseDTO(
                department.getId(),
                department.getName(),
                department.isActive()
        );
    }

    @Transactional
    public DepartmentResponseDTO update(UUID id, DepartmentRequestDTO dto) {
        Department department = findEntityById(id);

        if (departmentRepository.existsByNameIgnoreCaseAndIdNot(dto.name(), id)) {
            throw new ConstraintException("Departamento já cadastrado.");
        }

        department.update(dto.name());
        Department saved = departmentRepository.save(department);
        return toResponseDTO(saved);
    }

    @Transactional
    public void delete(UUID id) {
        Department department = findEntityById(id);

        if (employeeRepository.existsByDepartmentId(id)) {
            throw new ConstraintException("Não é possível excluir um departamento associado a funcionários.");
        }

        departmentRepository.delete(department);
    }

}
