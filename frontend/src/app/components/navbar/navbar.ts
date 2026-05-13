import { Component } from '@angular/core';

@Component({
  selector: 'app-navbar',
  imports: [],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
})
export class NavbarComponent {
  logged: boolean = true; //es hasta agregar el token
  isDropdownOpen: boolean = false;
  toggleDropdown(){
    this.isDropdownOpen = !this.isDropdownOpen;
  }
  cerrarSesion(){
    //despues va a borrar el token
    this.logged = false;
    this.isDropdownOpen = false;
  }
}
