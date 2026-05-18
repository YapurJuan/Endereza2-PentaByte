package pentabyte.endereza2.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity // indica a SpringBoot que debe crear una tabla en la BDD
public class Persona implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String apellido;
    private String email;
    private String telefono;

    // Variables de acceso a cuenta:
    private String dni;
    private String password;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "persona_roles",
            joinColumns = @JoinColumn(name = "persona_id"),
            inverseJoinColumns = @JoinColumn(name = "rol_id")
    )
    private Set<Rol> roles = new HashSet<>();


    //  METODOS DE SPRING SECURITY (UserDetails)

    // Qué permisos o roles tiene este usuario
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Set<SimpleGrantedAuthority> authorities = new HashSet<>();
        
        // Agregamos los nombres de los Roles (ej: "ROL_ADMIN")
        roles.forEach(rol -> {
            authorities.add(new SimpleGrantedAuthority(rol.getNombre()));
        });
        
        return authorities;
    }

    // Cual es la contrasenia
    @Override
    public String getPassword() {
        // Le pasamos el passwd a Spring
        return this.password;
    }

    // Cual es el nombre de usuario (dni)
    @Override
    public String getUsername() {
        // En Endereza2, usamos el dni para iniciar sesion
        return this.dni;
    }

    //Controles de estado de la cuenta
    //(Retornamos 'true' en todos para indicar que la cuenta está activa y no está bloqueada)
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
