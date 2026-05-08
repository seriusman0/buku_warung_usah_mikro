package com.bukuwarung.app.data.db;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.bukuwarung.app.data.db.dao.ProductBarcodeDao;
import com.bukuwarung.app.data.db.dao.ProductBarcodeDao_Impl;
import com.bukuwarung.app.data.db.dao.ProductDao;
import com.bukuwarung.app.data.db.dao.ProductDao_Impl;
import com.bukuwarung.app.data.db.dao.StockLogDao;
import com.bukuwarung.app.data.db.dao.StockLogDao_Impl;
import com.bukuwarung.app.data.db.dao.StoreDao;
import com.bukuwarung.app.data.db.dao.StoreDao_Impl;
import com.bukuwarung.app.data.db.dao.TransactionDao;
import com.bukuwarung.app.data.db.dao.TransactionDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile StoreDao _storeDao;

  private volatile ProductDao _productDao;

  private volatile ProductBarcodeDao _productBarcodeDao;

  private volatile TransactionDao _transactionDao;

  private volatile StockLogDao _stockLogDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(2) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `store` (`id` INTEGER NOT NULL, `name` TEXT NOT NULL, `ownerName` TEXT NOT NULL, `phone` TEXT NOT NULL, `address` TEXT NOT NULL, `adminPasswordHash` TEXT NOT NULL, `receiptFooter` TEXT NOT NULL, `logoPath` TEXT, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `product` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `sellPrice` INTEGER NOT NULL, `stock` INTEGER NOT NULL, `category` TEXT NOT NULL, `isActive` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_product_name` ON `product` (`name`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `product_barcode` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `productId` INTEGER NOT NULL, `barcode` TEXT NOT NULL, FOREIGN KEY(`productId`) REFERENCES `product`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_product_barcode_productId` ON `product_barcode` (`productId`)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_product_barcode_barcode` ON `product_barcode` (`barcode`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `transaction_header` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `timestamp` INTEGER NOT NULL, `discountAmount` INTEGER NOT NULL, `paymentMethod` TEXT NOT NULL, `amountPaid` INTEGER NOT NULL, `status` TEXT NOT NULL, `cashierName` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `transaction_item` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `transactionId` INTEGER NOT NULL, `productId` INTEGER NOT NULL, `productName` TEXT NOT NULL, `priceSnapshot` INTEGER NOT NULL, `quantity` INTEGER NOT NULL, FOREIGN KEY(`transactionId`) REFERENCES `transaction_header`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_transaction_item_transactionId` ON `transaction_item` (`transactionId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `stock_log` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `productId` INTEGER NOT NULL, `productName` TEXT NOT NULL, `delta` INTEGER NOT NULL, `reason` TEXT NOT NULL, `note` TEXT NOT NULL, `timestamp` INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_log_productId` ON `stock_log` (`productId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_stock_log_timestamp` ON `stock_log` (`timestamp`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'ad3d46d3a77f8d1fe8f9db65e9ef3ac2')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `store`");
        db.execSQL("DROP TABLE IF EXISTS `product`");
        db.execSQL("DROP TABLE IF EXISTS `product_barcode`");
        db.execSQL("DROP TABLE IF EXISTS `transaction_header`");
        db.execSQL("DROP TABLE IF EXISTS `transaction_item`");
        db.execSQL("DROP TABLE IF EXISTS `stock_log`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsStore = new HashMap<String, TableInfo.Column>(8);
        _columnsStore.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStore.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStore.put("ownerName", new TableInfo.Column("ownerName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStore.put("phone", new TableInfo.Column("phone", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStore.put("address", new TableInfo.Column("address", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStore.put("adminPasswordHash", new TableInfo.Column("adminPasswordHash", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStore.put("receiptFooter", new TableInfo.Column("receiptFooter", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStore.put("logoPath", new TableInfo.Column("logoPath", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysStore = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesStore = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoStore = new TableInfo("store", _columnsStore, _foreignKeysStore, _indicesStore);
        final TableInfo _existingStore = TableInfo.read(db, "store");
        if (!_infoStore.equals(_existingStore)) {
          return new RoomOpenHelper.ValidationResult(false, "store(com.bukuwarung.app.data.db.entity.StoreEntity).\n"
                  + " Expected:\n" + _infoStore + "\n"
                  + " Found:\n" + _existingStore);
        }
        final HashMap<String, TableInfo.Column> _columnsProduct = new HashMap<String, TableInfo.Column>(6);
        _columnsProduct.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProduct.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProduct.put("sellPrice", new TableInfo.Column("sellPrice", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProduct.put("stock", new TableInfo.Column("stock", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProduct.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProduct.put("isActive", new TableInfo.Column("isActive", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysProduct = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesProduct = new HashSet<TableInfo.Index>(1);
        _indicesProduct.add(new TableInfo.Index("index_product_name", false, Arrays.asList("name"), Arrays.asList("ASC")));
        final TableInfo _infoProduct = new TableInfo("product", _columnsProduct, _foreignKeysProduct, _indicesProduct);
        final TableInfo _existingProduct = TableInfo.read(db, "product");
        if (!_infoProduct.equals(_existingProduct)) {
          return new RoomOpenHelper.ValidationResult(false, "product(com.bukuwarung.app.data.db.entity.ProductEntity).\n"
                  + " Expected:\n" + _infoProduct + "\n"
                  + " Found:\n" + _existingProduct);
        }
        final HashMap<String, TableInfo.Column> _columnsProductBarcode = new HashMap<String, TableInfo.Column>(3);
        _columnsProductBarcode.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductBarcode.put("productId", new TableInfo.Column("productId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsProductBarcode.put("barcode", new TableInfo.Column("barcode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysProductBarcode = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysProductBarcode.add(new TableInfo.ForeignKey("product", "CASCADE", "NO ACTION", Arrays.asList("productId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesProductBarcode = new HashSet<TableInfo.Index>(2);
        _indicesProductBarcode.add(new TableInfo.Index("index_product_barcode_productId", false, Arrays.asList("productId"), Arrays.asList("ASC")));
        _indicesProductBarcode.add(new TableInfo.Index("index_product_barcode_barcode", true, Arrays.asList("barcode"), Arrays.asList("ASC")));
        final TableInfo _infoProductBarcode = new TableInfo("product_barcode", _columnsProductBarcode, _foreignKeysProductBarcode, _indicesProductBarcode);
        final TableInfo _existingProductBarcode = TableInfo.read(db, "product_barcode");
        if (!_infoProductBarcode.equals(_existingProductBarcode)) {
          return new RoomOpenHelper.ValidationResult(false, "product_barcode(com.bukuwarung.app.data.db.entity.ProductBarcodeEntity).\n"
                  + " Expected:\n" + _infoProductBarcode + "\n"
                  + " Found:\n" + _existingProductBarcode);
        }
        final HashMap<String, TableInfo.Column> _columnsTransactionHeader = new HashMap<String, TableInfo.Column>(7);
        _columnsTransactionHeader.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactionHeader.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactionHeader.put("discountAmount", new TableInfo.Column("discountAmount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactionHeader.put("paymentMethod", new TableInfo.Column("paymentMethod", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactionHeader.put("amountPaid", new TableInfo.Column("amountPaid", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactionHeader.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactionHeader.put("cashierName", new TableInfo.Column("cashierName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysTransactionHeader = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesTransactionHeader = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoTransactionHeader = new TableInfo("transaction_header", _columnsTransactionHeader, _foreignKeysTransactionHeader, _indicesTransactionHeader);
        final TableInfo _existingTransactionHeader = TableInfo.read(db, "transaction_header");
        if (!_infoTransactionHeader.equals(_existingTransactionHeader)) {
          return new RoomOpenHelper.ValidationResult(false, "transaction_header(com.bukuwarung.app.data.db.entity.TransactionEntity).\n"
                  + " Expected:\n" + _infoTransactionHeader + "\n"
                  + " Found:\n" + _existingTransactionHeader);
        }
        final HashMap<String, TableInfo.Column> _columnsTransactionItem = new HashMap<String, TableInfo.Column>(6);
        _columnsTransactionItem.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactionItem.put("transactionId", new TableInfo.Column("transactionId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactionItem.put("productId", new TableInfo.Column("productId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactionItem.put("productName", new TableInfo.Column("productName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactionItem.put("priceSnapshot", new TableInfo.Column("priceSnapshot", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTransactionItem.put("quantity", new TableInfo.Column("quantity", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysTransactionItem = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysTransactionItem.add(new TableInfo.ForeignKey("transaction_header", "CASCADE", "NO ACTION", Arrays.asList("transactionId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesTransactionItem = new HashSet<TableInfo.Index>(1);
        _indicesTransactionItem.add(new TableInfo.Index("index_transaction_item_transactionId", false, Arrays.asList("transactionId"), Arrays.asList("ASC")));
        final TableInfo _infoTransactionItem = new TableInfo("transaction_item", _columnsTransactionItem, _foreignKeysTransactionItem, _indicesTransactionItem);
        final TableInfo _existingTransactionItem = TableInfo.read(db, "transaction_item");
        if (!_infoTransactionItem.equals(_existingTransactionItem)) {
          return new RoomOpenHelper.ValidationResult(false, "transaction_item(com.bukuwarung.app.data.db.entity.TransactionItemEntity).\n"
                  + " Expected:\n" + _infoTransactionItem + "\n"
                  + " Found:\n" + _existingTransactionItem);
        }
        final HashMap<String, TableInfo.Column> _columnsStockLog = new HashMap<String, TableInfo.Column>(7);
        _columnsStockLog.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockLog.put("productId", new TableInfo.Column("productId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockLog.put("productName", new TableInfo.Column("productName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockLog.put("delta", new TableInfo.Column("delta", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockLog.put("reason", new TableInfo.Column("reason", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockLog.put("note", new TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStockLog.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysStockLog = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesStockLog = new HashSet<TableInfo.Index>(2);
        _indicesStockLog.add(new TableInfo.Index("index_stock_log_productId", false, Arrays.asList("productId"), Arrays.asList("ASC")));
        _indicesStockLog.add(new TableInfo.Index("index_stock_log_timestamp", false, Arrays.asList("timestamp"), Arrays.asList("ASC")));
        final TableInfo _infoStockLog = new TableInfo("stock_log", _columnsStockLog, _foreignKeysStockLog, _indicesStockLog);
        final TableInfo _existingStockLog = TableInfo.read(db, "stock_log");
        if (!_infoStockLog.equals(_existingStockLog)) {
          return new RoomOpenHelper.ValidationResult(false, "stock_log(com.bukuwarung.app.data.db.entity.StockLogEntity).\n"
                  + " Expected:\n" + _infoStockLog + "\n"
                  + " Found:\n" + _existingStockLog);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "ad3d46d3a77f8d1fe8f9db65e9ef3ac2", "638e700cc3e1d13e8c0451f1ffe0f7cb");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "store","product","product_barcode","transaction_header","transaction_item","stock_log");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `store`");
      _db.execSQL("DELETE FROM `product`");
      _db.execSQL("DELETE FROM `product_barcode`");
      _db.execSQL("DELETE FROM `transaction_header`");
      _db.execSQL("DELETE FROM `transaction_item`");
      _db.execSQL("DELETE FROM `stock_log`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(StoreDao.class, StoreDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ProductDao.class, ProductDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ProductBarcodeDao.class, ProductBarcodeDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(TransactionDao.class, TransactionDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(StockLogDao.class, StockLogDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public StoreDao storeDao() {
    if (_storeDao != null) {
      return _storeDao;
    } else {
      synchronized(this) {
        if(_storeDao == null) {
          _storeDao = new StoreDao_Impl(this);
        }
        return _storeDao;
      }
    }
  }

  @Override
  public ProductDao productDao() {
    if (_productDao != null) {
      return _productDao;
    } else {
      synchronized(this) {
        if(_productDao == null) {
          _productDao = new ProductDao_Impl(this);
        }
        return _productDao;
      }
    }
  }

  @Override
  public ProductBarcodeDao productBarcodeDao() {
    if (_productBarcodeDao != null) {
      return _productBarcodeDao;
    } else {
      synchronized(this) {
        if(_productBarcodeDao == null) {
          _productBarcodeDao = new ProductBarcodeDao_Impl(this);
        }
        return _productBarcodeDao;
      }
    }
  }

  @Override
  public TransactionDao transactionDao() {
    if (_transactionDao != null) {
      return _transactionDao;
    } else {
      synchronized(this) {
        if(_transactionDao == null) {
          _transactionDao = new TransactionDao_Impl(this);
        }
        return _transactionDao;
      }
    }
  }

  @Override
  public StockLogDao stockLogDao() {
    if (_stockLogDao != null) {
      return _stockLogDao;
    } else {
      synchronized(this) {
        if(_stockLogDao == null) {
          _stockLogDao = new StockLogDao_Impl(this);
        }
        return _stockLogDao;
      }
    }
  }
}
