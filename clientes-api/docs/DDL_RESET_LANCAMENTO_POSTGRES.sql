-- Zera a marca "lançamento / novidade" e marca só alguns destaques reais.

UPDATE meusservicos.produto
   SET lancamento = FALSE;

UPDATE meusservicos.produto
   SET lancamento = TRUE
 WHERE descricao IN (
   'Bem casado',
   'Torta de frango',
   'Pizza calabresa',
   'Croissant de chocolate',
   'Açaí na tigela'
 );
