package com.netinventory.api.services;

import com.netinventory.api.models.*;
import com.netinventory.api.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class DbSeederService implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProviderRepository providerRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        System.out.println("====== INICIANDO PROCESO DE SEMBRADO DE BASE DE DATOS ======");

        // 1. Crear Vista SQL relacional en SQLite
        try {
            jdbcTemplate.execute("DROP VIEW IF EXISTS v_prestamos_detalles;");
            jdbcTemplate.execute(
                "CREATE VIEW v_prestamos_detalles AS " +
                "SELECT " +
                "    l.id AS Prestamo_Id, " +
                "    e.name AS Equipo, " +
                "    e.brand AS Marca, " +
                "    e.model AS Modelo, " +
                "    e.serial_number AS Nro_Serie, " +
                "    u_borrower.name AS Solicitante, " +
                "    u_approver.name AS Aprobador, " +
                "    l.start_date AS Fecha_Inicio, " +
                "    l.end_date AS Fecha_Fin, " +
                "    l.status AS Estado_Prestamo " +
                "FROM loans l " +
                "INNER JOIN equipments e ON l.equipment_id = e.id " +
                "INNER JOIN users u_borrower ON l.borrower_id = u_borrower.id " +
                "INNER JOIN users u_approver ON l.approver_id = u_approver.id;"
            );
            System.out.println("Vista SQL relacional 'v_prestamos_detalles' creada exitosamente.");
        } catch (Exception ex) {
            System.err.println("Error creando la Vista SQL: " + ex.getMessage());
        }

        // Si ya hay usuarios, asumimos que no hace falta sembrar de nuevo.
        // Pero el C# original hace limpieza total en cada inicio para pruebas.
        // Vamos a seguir el comportamiento del C# original haciendo limpieza y sembrado.
        try {
            reviewRepository.deleteAllInBatch();
            loanRepository.deleteAllInBatch();
            equipmentRepository.deleteAllInBatch();
            providerRepository.deleteAllInBatch();
            userRepository.deleteAllInBatch();
            System.out.println("Tablas base limpiadas para evitar duplicados.");
        } catch (Exception ex) {
            System.err.println("Error limpiando las tablas base: " + ex.getMessage());
        }

        // 2. Registro de Usuarios de prueba
        User user = new User("Juan Perez", "usuario@test.com", "123", Role.USUARIO);
        User tecnico = new User("Carlos Martinez", "tecnico@test.com", "123", Role.TECNICO);
        User admin = new User("Ana Gomez", "admin@test.com", "123", Role.ADMIN);

        userRepository.save(user);
        userRepository.save(tecnico);
        userRepository.save(admin);
        System.out.println("Usuarios de prueba registrados.");

        // 3. Registro de Proveedores de prueba
        Provider provider1 = new Provider("TechSupply Co.", "John Doe", "555-0192", "john@techsupply.com");
        Provider provider2 = new Provider("NetConnect Solutions", "Jane Smith", "555-0481", "jane@netconnect.com");

        providerRepository.save(provider1);
        providerRepository.save(provider2);
        System.out.println("Proveedores de prueba registrados.");

        // 4. Registro de Equipos del inventario
        Equipment eq1 = new Equipment("Router C1111", "Cisco", "C1111-4P", "SN-9823741", "Disponible", provider1);
        Equipment eq2 = new Equipment("Switch Catalyst 2960", "Cisco", "WS-C2960-24TC-L", "SN-1029384", "En uso", provider1);
        Equipment eq3 = new Equipment("ThinkPad T14", "Lenovo", "Gen 2", "PF-2B3C4D", "Disponible", provider1);
        Equipment eq4 = new Equipment("Access Point Aironet 2800", "Cisco", "AIR-AP2802I-E-K9", "SN-2048591", "Disponible", provider2);
        Equipment eq5 = new Equipment("Firewall FortiGate 60F", "Fortinet", "FG-60F", "SN-3049182", "Disponible", provider1);
        Equipment eq6 = new Equipment("Servidor PowerEdge R750", "Dell", "PE-R750", "SN-4029481", "Mantenimiento", provider1);

        equipmentRepository.save(eq1);
        equipmentRepository.save(eq2);
        equipmentRepository.save(eq3);
        equipmentRepository.save(eq4);
        equipmentRepository.save(eq5);
        equipmentRepository.save(eq6);
        System.out.println("Equipos registrados.");

        // 5. Registro de Préstamos
        Loan loan1 = new Loan(eq2, user, tecnico, LocalDateTime.now().minusDays(3), "Activo");
        Loan loan2 = new Loan(eq3, user, admin, LocalDateTime.now().minusDays(7), "Devuelto");
        loan2.setEndDate(LocalDateTime.now().minusDays(1));

        loanRepository.save(loan1);
        loanRepository.save(loan2);
        System.out.println("Préstamos de prueba registrados.");

        // 6. Registro de Reseñas
        Review rev1 = new Review("Excelente ambiente de trabajo y los equipos son de última tecnología.", LocalDateTime.now().minusDays(2), "Resuelta", null, user);
        Review rev2 = new Review("Me gustaría contar con más stock de laptops ThinkPad disponibles en el inventario.", LocalDateTime.now().minusDays(5), "Pendiente", null, tecnico);

        reviewRepository.save(rev1);
        reviewRepository.save(rev2);
        System.out.println("Reseñas de prueba registradas.");

        System.out.println("====== PROCESO DE SEMBRADO COMPLETADO EXITOSAMENTE ======");
    }
}
