import { Component, inject, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormArray, ReactiveFormsModule, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef, MatDialogModule } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSnackBar } from '@angular/material/snack-bar';
import { forkJoin } from 'rxjs';
import { PratoService } from '../../../core/services/prato.service';
import { CategoriaService } from '../../../core/services/categoria.service';
import { IngredienteService } from '../../../core/services/ingrediente.service';
import { FichaTecnicaService } from '../../../core/services/ficha-tecnica.service';
import { Prato, Categoria, Ingrediente } from '../../../core/models/models';

@Component({
  selector: 'app-prato-form',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, MatDialogModule, MatFormFieldModule,
    MatInputModule, MatSelectModule, MatButtonModule, MatIconModule
  ],
  templateUrl: './prato-form.dialog.html',
  styleUrl: './prato-form.dialog.scss'
})
export class PratoFormDialog implements OnInit {
  private fb = inject(FormBuilder);
  private pratoService = inject(PratoService);
  private categoriaService = inject(CategoriaService);
  private ingredienteService = inject(IngredienteService);
  private fichaService = inject(FichaTecnicaService);
  private snack = inject(MatSnackBar);
  ref = inject(MatDialogRef<PratoFormDialog>);
  prato = inject<Prato | null>(MAT_DIALOG_DATA);

  categorias = signal<Categoria[]>([]);
  ingredientes = signal<Ingrediente[]>([]);
  salvando = signal(false);

  form = this.fb.group({
    nome: ['', [Validators.required, Validators.minLength(2)]],
    descricao: [''],
    fotoUrl: [''],
    precoVenda: [0, [Validators.required, Validators.min(0.01)]],
    tempoPreparoMin: [null as number | null],
    categoriaId: [null as number | null, Validators.required],
    rendimento: [1, [Validators.required, Validators.min(0.001)]],
    modoPreparo: [''],
    itens: this.fb.array([])
  });

  get itens(): FormArray { return this.form.get('itens') as FormArray; }

  ngOnInit(): void {
    forkJoin({
      cats: this.categoriaService.listarPublico(),
      ings: this.ingredienteService.listar()
    }).subscribe(({ cats, ings }) => {
      this.categorias.set(cats);
      this.ingredientes.set(ings.content ?? []);
      if (this.prato) this.carregarPrato();
    });
  }

  private carregarPrato(): void {
    const p = this.prato!;
    this.form.patchValue({
      nome: p.nome, descricao: p.descricao, fotoUrl: p.fotoUrl,
      precoVenda: p.precoVenda, tempoPreparoMin: p.tempoPreparoMin,
      categoriaId: p.categoria?.id
    });
    // Carrega ficha técnica existente
    this.fichaService.buscarPorPrato(p.id).subscribe({
      next: (ficha) => {
        this.form.patchValue({ rendimento: ficha.rendimento, modoPreparo: ficha.modoPreparo });
        ficha.itens.forEach(i => this.adicionarItem(i.ingredienteId, i.quantidade, i.fatorCorrecao));
      },
      error: () => {}
    });
  }

  adicionarItem(ingredienteId: number | null = null, quantidade = 0, fatorCorrecao = 1): void {
    this.itens.push(this.fb.group({
      ingredienteId: [ingredienteId, Validators.required],
      quantidade: [quantidade, [Validators.required, Validators.min(0.001)]],
      fatorCorrecao: [fatorCorrecao, [Validators.required, Validators.min(1)]]
    }));
  }

  removerItem(i: number): void { this.itens.removeAt(i); }

  salvar(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    this.salvando.set(true);
    const v = this.form.getRawValue();
    const pratoReq = {
      nome: v.nome!, descricao: v.descricao || undefined, fotoUrl: v.fotoUrl || undefined,
      precoVenda: v.precoVenda!, tempoPreparoMin: v.tempoPreparoMin || undefined,
      categoriaId: v.categoriaId!
    };

    const aposSalvar = (pratoId: number) => {
      if (this.itens.length > 0) {
        const fichaReq = {
          pratoId, rendimento: v.rendimento!, modoPreparo: v.modoPreparo || undefined,
          itens: v.itens as any[]
        };
        const obs = this.prato
          ? this.fichaService.atualizar(pratoId, fichaReq)
          : this.fichaService.salvar(fichaReq);
        obs.subscribe({
          next: () => this.finalizar(),
          error: () => { this.snack.open('Prato salvo, verifique a ficha técnica', 'Fechar', { duration: 3000 }); this.finalizar(); }
        });
      } else {
        this.finalizar();
      }
    };

    if (this.prato) {
      this.pratoService.atualizar(this.prato.id, pratoReq).subscribe({
        next: () => aposSalvar(this.prato!.id),
        error: () => this.salvando.set(false)
      });
    } else {
      this.pratoService.criar(pratoReq).subscribe({
        next: (novo) => aposSalvar(novo.id),
        error: () => this.salvando.set(false)
      });
    }
  }

  private finalizar(): void {
    this.snack.open('Prato salvo com sucesso!', 'Fechar', { duration: 2500 });
    this.ref.close(true);
  }
}
