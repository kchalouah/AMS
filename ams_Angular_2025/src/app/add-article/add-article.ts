import { Component, OnInit } from '@angular/core';
import { Article } from '../services/article';
import { Provider } from '../services/provider';
import { Router } from '@angular/router';

@Component({
  selector: 'app-add-article',
  standalone: false,
  templateUrl: './add-article.html',
  styleUrl: './add-article.css'
})
export class AddArticle implements OnInit {
  providers: any;
  article: any = {
    libelle: '',
    price: 0,
    providerId: null
  };
  selectedFile: File | null = null;
  imagePreview: string | null = null;

  constructor(private articleService: Article, private providerService: Provider, private router: Router) { }

  ngOnInit(): void {
    this.loadProviders();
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

  createArticle() {
    const formData = new FormData();
    formData.append('libelle', this.article.libelle);
    formData.append('price', this.article.price.toString());
    formData.append('providerId', this.article.providerId);

    if (this.selectedFile) {
      formData.append('file', this.selectedFile);
    }

    this.articleService.addArticleWithImage(formData).subscribe({
      next: (response) => {
        console.log('Article created successfully', response);
        this.router.navigate(['listArticles']);
      },
      error: (err) => {
        console.error('Error creating article', err);
      }
    });
  }

  loadProviders(): void {
    this.providerService.getProviders().subscribe({
      next: (data) => this.providers = data,
      error: (err) => console.error('Erreur lors du chargement des fournisseurs:', err)
    });
  }
}
