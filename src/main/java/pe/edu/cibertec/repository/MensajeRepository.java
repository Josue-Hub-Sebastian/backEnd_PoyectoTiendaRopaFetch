package pe.edu.cibertec.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.cibertec.entity.Mensaje;

import java.util.List;

@Repository
public interface MensajeRepository extends JpaRepository<Mensaje, Integer> {

    // Todos los mensajes de una conversación con un cliente
    @Query("SELECT m FROM Mensaje m WHERE m.usuario.idUsuario = :idUsuario ORDER BY m.fechaEnvio ASC")
    List<Mensaje> findConversacionByUsuario(@Param("idUsuario") Integer idUsuario);

    // Clientes que tienen al menos un mensaje (para lista del admin)
    @Query("""
        SELECT DISTINCT m.usuario FROM Mensaje m
        WHERE m.usuario.rol.nombreRol = 'comprador'
        ORDER BY m.usuario.nombre
        """)
    List<pe.edu.cibertec.entity.Usuario> findClientesConMensajes();

    // Contar mensajes sin leer del cliente hacia el admin
    @Query("""
        SELECT COUNT(m) FROM Mensaje m
        WHERE m.usuario.idUsuario = :idUsuario
          AND m.remitente = 'CLIENTE'
          AND m.leido = false
        """)
    long countSinLeerDeCliente(@Param("idUsuario") Integer idUsuario);

    // Contar mensajes sin leer del admin hacia el cliente
    @Query("""
        SELECT COUNT(m) FROM Mensaje m
        WHERE m.usuario.idUsuario = :idUsuario
          AND m.remitente = 'ADMIN'
          AND m.leido = false
        """)
    long countSinLeerDeAdmin(@Param("idUsuario") Integer idUsuario);

    // Marcar mensajes como leídos (admin lee mensajes del cliente)
    @Modifying
    @Query("""
        UPDATE Mensaje m SET m.leido = true
        WHERE m.usuario.idUsuario = :idUsuario
          AND m.remitente = 'CLIENTE'
          AND m.leido = false
        """)
    void marcarLeidosDeCliente(@Param("idUsuario") Integer idUsuario);

    // Marcar mensajes del admin como leídos (cliente los lee)
    @Modifying
    @Query("""
        UPDATE Mensaje m SET m.leido = true
        WHERE m.usuario.idUsuario = :idUsuario
          AND m.remitente = 'ADMIN'
          AND m.leido = false
        """)
    void marcarLeidosDeAdmin(@Param("idUsuario") Integer idUsuario);
}