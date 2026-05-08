package com.bukuwarung.app.data.db.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.LongSparseArray;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.bukuwarung.app.data.db.entity.ProductBarcodeEntity;
import com.bukuwarung.app.data.db.entity.ProductEntity;
import com.bukuwarung.app.data.db.entity.ProductWithBarcodes;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ProductDao_Impl implements ProductDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ProductEntity> __insertionAdapterOfProductEntity;

  private final SharedSQLiteStatement __preparedStmtOfSoftDelete;

  private final SharedSQLiteStatement __preparedStmtOfUpdateStock;

  public ProductDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfProductEntity = new EntityInsertionAdapter<ProductEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `product` (`id`,`name`,`sellPrice`,`stock`,`category`,`isActive`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ProductEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindLong(3, entity.getSellPrice());
        statement.bindLong(4, entity.getStock());
        statement.bindString(5, entity.getCategory());
        final int _tmp = entity.isActive() ? 1 : 0;
        statement.bindLong(6, _tmp);
      }
    };
    this.__preparedStmtOfSoftDelete = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE product SET isActive = 0 WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateStock = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE product SET stock = stock + ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object save(final ProductEntity product, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfProductEntity.insertAndReturnId(product);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object softDelete(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSoftDelete.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfSoftDelete.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateStock(final long productId, final int delta,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateStock.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, delta);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, productId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateStock.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ProductWithBarcodes>> getAllProducts() {
    final String _sql = "SELECT * FROM product WHERE isActive = 1 ORDER BY id DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"product_barcode",
        "product"}, new Callable<List<ProductWithBarcodes>>() {
      @Override
      @NonNull
      public List<ProductWithBarcodes> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
            final int _cursorIndexOfSellPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "sellPrice");
            final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
            final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
            final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
            final LongSparseArray<ArrayList<ProductBarcodeEntity>> _collectionBarcodes = new LongSparseArray<ArrayList<ProductBarcodeEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionBarcodes.containsKey(_tmpKey)) {
                _collectionBarcodes.put(_tmpKey, new ArrayList<ProductBarcodeEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipproductBarcodeAscomBukuwarungAppDataDbEntityProductBarcodeEntity(_collectionBarcodes);
            final List<ProductWithBarcodes> _result = new ArrayList<ProductWithBarcodes>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final ProductWithBarcodes _item;
              final ProductEntity _tmpProduct;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpName;
              _tmpName = _cursor.getString(_cursorIndexOfName);
              final long _tmpSellPrice;
              _tmpSellPrice = _cursor.getLong(_cursorIndexOfSellPrice);
              final int _tmpStock;
              _tmpStock = _cursor.getInt(_cursorIndexOfStock);
              final String _tmpCategory;
              _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
              final boolean _tmpIsActive;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsActive);
              _tmpIsActive = _tmp != 0;
              _tmpProduct = new ProductEntity(_tmpId,_tmpName,_tmpSellPrice,_tmpStock,_tmpCategory,_tmpIsActive);
              final ArrayList<ProductBarcodeEntity> _tmpBarcodesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpBarcodesCollection = _collectionBarcodes.get(_tmpKey_1);
              _item = new ProductWithBarcodes(_tmpProduct,_tmpBarcodesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ProductWithBarcodes>> searchProducts(final String query) {
    final String _sql = "\n"
            + "        SELECT DISTINCT p.* FROM product p\n"
            + "        LEFT JOIN product_barcode pb ON p.id = pb.productId\n"
            + "        WHERE p.isActive = 1 AND (p.name LIKE '%' || ? || '%' OR pb.barcode LIKE '%' || ? || '%')\n"
            + "        ORDER BY p.name ASC\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    _argIndex = 2;
    _statement.bindString(_argIndex, query);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"product_barcode",
        "product"}, new Callable<List<ProductWithBarcodes>>() {
      @Override
      @NonNull
      public List<ProductWithBarcodes> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
            final int _cursorIndexOfSellPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "sellPrice");
            final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
            final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
            final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
            final LongSparseArray<ArrayList<ProductBarcodeEntity>> _collectionBarcodes = new LongSparseArray<ArrayList<ProductBarcodeEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionBarcodes.containsKey(_tmpKey)) {
                _collectionBarcodes.put(_tmpKey, new ArrayList<ProductBarcodeEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipproductBarcodeAscomBukuwarungAppDataDbEntityProductBarcodeEntity(_collectionBarcodes);
            final List<ProductWithBarcodes> _result = new ArrayList<ProductWithBarcodes>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final ProductWithBarcodes _item;
              final ProductEntity _tmpProduct;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpName;
              _tmpName = _cursor.getString(_cursorIndexOfName);
              final long _tmpSellPrice;
              _tmpSellPrice = _cursor.getLong(_cursorIndexOfSellPrice);
              final int _tmpStock;
              _tmpStock = _cursor.getInt(_cursorIndexOfStock);
              final String _tmpCategory;
              _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
              final boolean _tmpIsActive;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsActive);
              _tmpIsActive = _tmp != 0;
              _tmpProduct = new ProductEntity(_tmpId,_tmpName,_tmpSellPrice,_tmpStock,_tmpCategory,_tmpIsActive);
              final ArrayList<ProductBarcodeEntity> _tmpBarcodesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpBarcodesCollection = _collectionBarcodes.get(_tmpKey_1);
              _item = new ProductWithBarcodes(_tmpProduct,_tmpBarcodesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getByBarcode(final String barcode,
      final Continuation<? super ProductWithBarcodes> $completion) {
    final String _sql = "SELECT p.* FROM product p INNER JOIN product_barcode pb ON p.id = pb.productId WHERE pb.barcode = ? AND p.isActive = 1 LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, barcode);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<ProductWithBarcodes>() {
      @Override
      @Nullable
      public ProductWithBarcodes call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
            final int _cursorIndexOfSellPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "sellPrice");
            final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
            final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
            final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
            final LongSparseArray<ArrayList<ProductBarcodeEntity>> _collectionBarcodes = new LongSparseArray<ArrayList<ProductBarcodeEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionBarcodes.containsKey(_tmpKey)) {
                _collectionBarcodes.put(_tmpKey, new ArrayList<ProductBarcodeEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipproductBarcodeAscomBukuwarungAppDataDbEntityProductBarcodeEntity(_collectionBarcodes);
            final ProductWithBarcodes _result;
            if (_cursor.moveToFirst()) {
              final ProductEntity _tmpProduct;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpName;
              _tmpName = _cursor.getString(_cursorIndexOfName);
              final long _tmpSellPrice;
              _tmpSellPrice = _cursor.getLong(_cursorIndexOfSellPrice);
              final int _tmpStock;
              _tmpStock = _cursor.getInt(_cursorIndexOfStock);
              final String _tmpCategory;
              _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
              final boolean _tmpIsActive;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsActive);
              _tmpIsActive = _tmp != 0;
              _tmpProduct = new ProductEntity(_tmpId,_tmpName,_tmpSellPrice,_tmpStock,_tmpCategory,_tmpIsActive);
              final ArrayList<ProductBarcodeEntity> _tmpBarcodesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpBarcodesCollection = _collectionBarcodes.get(_tmpKey_1);
              _result = new ProductWithBarcodes(_tmpProduct,_tmpBarcodesCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getById(final long id,
      final Continuation<? super ProductWithBarcodes> $completion) {
    final String _sql = "SELECT * FROM product WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<ProductWithBarcodes>() {
      @Override
      @Nullable
      public ProductWithBarcodes call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
            final int _cursorIndexOfSellPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "sellPrice");
            final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
            final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
            final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
            final LongSparseArray<ArrayList<ProductBarcodeEntity>> _collectionBarcodes = new LongSparseArray<ArrayList<ProductBarcodeEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionBarcodes.containsKey(_tmpKey)) {
                _collectionBarcodes.put(_tmpKey, new ArrayList<ProductBarcodeEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipproductBarcodeAscomBukuwarungAppDataDbEntityProductBarcodeEntity(_collectionBarcodes);
            final ProductWithBarcodes _result;
            if (_cursor.moveToFirst()) {
              final ProductEntity _tmpProduct;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpName;
              _tmpName = _cursor.getString(_cursorIndexOfName);
              final long _tmpSellPrice;
              _tmpSellPrice = _cursor.getLong(_cursorIndexOfSellPrice);
              final int _tmpStock;
              _tmpStock = _cursor.getInt(_cursorIndexOfStock);
              final String _tmpCategory;
              _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
              final boolean _tmpIsActive;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsActive);
              _tmpIsActive = _tmp != 0;
              _tmpProduct = new ProductEntity(_tmpId,_tmpName,_tmpSellPrice,_tmpStock,_tmpCategory,_tmpIsActive);
              final ArrayList<ProductBarcodeEntity> _tmpBarcodesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpBarcodesCollection = _collectionBarcodes.get(_tmpKey_1);
              _result = new ProductWithBarcodes(_tmpProduct,_tmpBarcodesCollection);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ProductWithBarcodes>> getLowStock(final int threshold) {
    final String _sql = "SELECT * FROM product WHERE isActive = 1 AND stock <= ? AND stock >= 0 ORDER BY stock ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, threshold);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"product_barcode",
        "product"}, new Callable<List<ProductWithBarcodes>>() {
      @Override
      @NonNull
      public List<ProductWithBarcodes> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
            final int _cursorIndexOfSellPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "sellPrice");
            final int _cursorIndexOfStock = CursorUtil.getColumnIndexOrThrow(_cursor, "stock");
            final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
            final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
            final LongSparseArray<ArrayList<ProductBarcodeEntity>> _collectionBarcodes = new LongSparseArray<ArrayList<ProductBarcodeEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionBarcodes.containsKey(_tmpKey)) {
                _collectionBarcodes.put(_tmpKey, new ArrayList<ProductBarcodeEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipproductBarcodeAscomBukuwarungAppDataDbEntityProductBarcodeEntity(_collectionBarcodes);
            final List<ProductWithBarcodes> _result = new ArrayList<ProductWithBarcodes>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final ProductWithBarcodes _item;
              final ProductEntity _tmpProduct;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpName;
              _tmpName = _cursor.getString(_cursorIndexOfName);
              final long _tmpSellPrice;
              _tmpSellPrice = _cursor.getLong(_cursorIndexOfSellPrice);
              final int _tmpStock;
              _tmpStock = _cursor.getInt(_cursorIndexOfStock);
              final String _tmpCategory;
              _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
              final boolean _tmpIsActive;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsActive);
              _tmpIsActive = _tmp != 0;
              _tmpProduct = new ProductEntity(_tmpId,_tmpName,_tmpSellPrice,_tmpStock,_tmpCategory,_tmpIsActive);
              final ArrayList<ProductBarcodeEntity> _tmpBarcodesCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpBarcodesCollection = _collectionBarcodes.get(_tmpKey_1);
              _item = new ProductWithBarcodes(_tmpProduct,_tmpBarcodesCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private void __fetchRelationshipproductBarcodeAscomBukuwarungAppDataDbEntityProductBarcodeEntity(
      @NonNull final LongSparseArray<ArrayList<ProductBarcodeEntity>> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, true, (map) -> {
        __fetchRelationshipproductBarcodeAscomBukuwarungAppDataDbEntityProductBarcodeEntity(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`productId`,`barcode` FROM `product_barcode` WHERE `productId` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "productId");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfProductId = 1;
      final int _cursorIndexOfBarcode = 2;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        final ArrayList<ProductBarcodeEntity> _tmpRelation = _map.get(_tmpKey);
        if (_tmpRelation != null) {
          final ProductBarcodeEntity _item_1;
          final long _tmpId;
          _tmpId = _cursor.getLong(_cursorIndexOfId);
          final long _tmpProductId;
          _tmpProductId = _cursor.getLong(_cursorIndexOfProductId);
          final String _tmpBarcode;
          _tmpBarcode = _cursor.getString(_cursorIndexOfBarcode);
          _item_1 = new ProductBarcodeEntity(_tmpId,_tmpProductId,_tmpBarcode);
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}
