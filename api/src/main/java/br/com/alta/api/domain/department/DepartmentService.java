package br.com.alta.api.domain.department;

import br.com.alta.api.domain.employee.EmployeeRepository;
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
    private final DepartmentMapper departmentMapper;

    @Transactional(readOnly = true)
    public Department findById(UUID id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException("Departamento com ID " + id + " não encontrado."));
    }

    @Transactional(readOnly = true)
    public List<Department> findAll() {
        return departmentRepository.findAll();
    }

    @Transactional
    public Department create(CreateDepartmentDTO dto) {
        if (departmentRepository.existsByNameIgnoreCase(dto.name())) {
            throw new ConstraintException("Departamento já cadastrado.");
        }

        Department department = departmentMapper.toEntity(dto);
        return departmentRepository.save(department);
    }

    @Transactional
    public Department update(UUID id, CreateDepartmentDTO dto) {
        Department department = findById(id);

        if (departmentRepository.existsByNameIgnoreCaseAndIdNot(dto.name(), id)) {
            throw new ConstraintException("Departamento já cadastrado.");
        }

        departmentMapper.updateEntity(dto, department);
        return departmentRepository.save(department);
    }

    @Transactional
    public void delete(UUID id) {
        Department department = findById(id);

        if (employeeRepository.existsByDepartmentId(id)) {
            throw new ConstraintException("Não é possível excluir um departamento associado a funcionários.");
        }

        departmentRepository.delete(department);
    }

}
