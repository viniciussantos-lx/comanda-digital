import { Injectable, signal, computed } from '@angular/core';
import { Prato } from '../models/models';

export interface ItemCarrinho {
  prato: Prato; quantidade: number; observacoes: string; subtotal: number;
}

@Injectable({ providedIn: 'root' })
export class CarrinhoService {
  private _itens = signal<ItemCarrinho[]>([]);
  itens = this._itens.asReadonly();
  total = computed(() => this._itens().reduce((acc, i) => acc + i.subtotal, 0));
  quantidadeTotal = computed(() => this._itens().reduce((acc, i) => acc + i.quantidade, 0));

  adicionar(prato: Prato, quantidade: number, observacoes: string): void {
    const itens = [...this._itens()];
    const idx = itens.findIndex(i => i.prato.id === prato.id && i.observacoes === observacoes);
    if (idx >= 0) {
      itens[idx].quantidade += quantidade;
      itens[idx].subtotal = itens[idx].prato.precoVenda * itens[idx].quantidade;
    } else {
      itens.push({ prato, quantidade, observacoes, subtotal: prato.precoVenda * quantidade });
    }
    this._itens.set(itens);
  }

  alterarQuantidade(idx: number, delta: number): void {
    const itens = [...this._itens()];
    itens[idx].quantidade = Math.max(1, itens[idx].quantidade + delta);
    itens[idx].subtotal = itens[idx].prato.precoVenda * itens[idx].quantidade;
    this._itens.set(itens);
  }

  remover(idx: number): void {
    const itens = [...this._itens()];
    itens.splice(idx, 1);
    this._itens.set(itens);
  }

  limpar(): void { this._itens.set([]); }
}
