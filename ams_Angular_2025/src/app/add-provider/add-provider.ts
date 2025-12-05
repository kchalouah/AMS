import { Component } from '@angular/core';
import { Provider } from '../services/provider';
import { Router } from '@angular/router';

@Component({
  selector: 'app-add-provider',
  standalone: false,
  templateUrl: './add-provider.html',
  styleUrl: './add-provider.css'
})
export class AddProvider {
  provider: any = {
    name: '',
    email: '',
    address: ''
  };
  selectedFile: File | null = null;
  imagePreview: string | null = null;

  constructor(private providerService: Provider, private router: Router) {
  }

  ngOnInit(): void {
  }

  onFileSelected(event: any) {
    const file = event.target.files[0];
    if (file) {
      this.selectedFile = file;

      // Create image preview
      const reader = new FileReader();
      reader.onload = (e: any) => {
        this.imagePreview = e.target.result;
      };
      reader.readAsDataURL(file);
    }
  }

  saveProvider() {
    const formData = new FormData();
    formData.append('name', this.provider.name);
    formData.append('email', this.provider.email);
    formData.append('address', this.provider.address);

    if (this.selectedFile) {
      formData.append('file', this.selectedFile);
    }

    this.providerService.saveProviderWithLogo(formData).subscribe({
      next: (data: any) => {
        console.log('Provider saved successfully', data);
        this.router.navigate(['listProviders']);
      },
      error: (err) => {
        console.error('Error adding provider', err);
      }
    });
  }
}
