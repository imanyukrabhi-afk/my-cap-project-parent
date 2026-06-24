using { my.bookshop.Books as BooksDB } from '../db/bookshop/Books';
service CatalogService @(require: 'User'){

    entity Books as projection on BooksDB;

}

using from './services/my-service';