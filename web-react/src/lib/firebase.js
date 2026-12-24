import { initializeApp, getApps } from "firebase/app";
import {
  getAuth,
  onAuthStateChanged,
  signInWithEmailAndPassword,
  createUserWithEmailAndPassword,
  sendPasswordResetEmail,
  signOut,
  updateProfile,
} from "firebase/auth";
import {
  getFirestore,
  collection,
  doc,
  getDoc,
  setDoc,
  deleteDoc,
  query,
  where,
  onSnapshot,
  serverTimestamp,
} from "firebase/firestore";

// Shared Firebase project configuration with Android App, Admin Panel & Legacy Web Store
export const firebaseConfig = {
  apiKey: "AIzaSyARCbJWVAl_pIUvhe6_izD-Ju--KMAqN-Y",
  authDomain: "the-spiritual-shop-6a89e.firebaseapp.com",
  projectId: "the-spiritual-shop-6a89e",
  storageBucket: "the-spiritual-shop-6a89e.firebasestorage.app",
  messagingSenderId: "862668663027",
  appId: "1:862668663027:android:ae295dee7b3fa083472f86",
};

const app = getApps().length ? getApps()[0] : initializeApp(firebaseConfig);
export const auth = getAuth(app);
export const db = getFirestore(app);

export {
  onAuthStateChanged,
  signInWithEmailAndPassword,
  createUserWithEmailAndPassword,
  sendPasswordResetEmail,
  signOut,
  updateProfile,
  collection,
  doc,
  getDoc,
  setDoc,
  deleteDoc,
  query,
  where,
  onSnapshot,
  serverTimestamp,
};
